-- Salt core security migration. Apply ONLY to the dedicated Salt Supabase project.
-- This migration replaces unsafe client-side membership creation with SECURITY DEFINER RPCs.
create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  username text unique,
  display_name text not null default '',
  avatar_url text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create table if not exists public.conversations (
  id uuid primary key default gen_random_uuid(),
  title text,
  is_group boolean not null default false,
  created_by uuid not null references auth.users(id),
  created_at timestamptz not null default now()
);
create table if not exists public.conversation_members (
  conversation_id uuid not null references public.conversations(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  role text not null default 'member' check (role in ('owner','moderator','member')),
  joined_at timestamptz not null default now(),
  primary key (conversation_id, user_id)
);
create table if not exists public.messages (
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid not null references public.conversations(id) on delete cascade,
  sender_id uuid not null references auth.users(id),
  body text,
  attachment_path text,
  attachment_type text,
  created_at timestamptz not null default now(),
  edited_at timestamptz,
  deleted_at timestamptz,
  constraint message_has_content check (coalesce(length(body),0) > 0 or attachment_path is not null)
);
create index if not exists messages_conversation_created_idx on public.messages(conversation_id, created_at desc);
create index if not exists members_user_idx on public.conversation_members(user_id);
create index if not exists profiles_username_idx on public.profiles(username);

create table if not exists public.message_receipts (
  message_id uuid not null references public.messages(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  delivered_at timestamptz,
  read_at timestamptz,
  primary key (message_id, user_id)
);

alter table public.profiles enable row level security;
alter table public.conversations enable row level security;
alter table public.conversation_members enable row level security;
alter table public.messages enable row level security;
alter table public.message_receipts enable row level security;

-- Remove the permissive draft policies from the initial schema.
drop policy if exists "profile owner can read own profile" on public.profiles;
drop policy if exists "profile owner can insert own profile" on public.profiles;
drop policy if exists "profile owner can update own profile" on public.profiles;
drop policy if exists "members can read their conversations" on public.conversations;
drop policy if exists "authenticated users can create conversations" on public.conversations;
drop policy if exists "members can read membership" on public.conversation_members;
drop policy if exists "creator can add initial members" on public.conversation_members;
drop policy if exists "members can read messages" on public.messages;
drop policy if exists "members can send messages as themselves" on public.messages;
drop policy if exists "senders can edit own messages" on public.messages;

create policy profiles_search_authenticated on public.profiles
for select to authenticated using (true);
create policy profiles_insert_self on public.profiles
for insert to authenticated with check (auth.uid() = id);
create policy profiles_update_self on public.profiles
for update to authenticated using (auth.uid() = id) with check (auth.uid() = id);

create policy conversations_read_members on public.conversations
for select to authenticated using (public.is_conversation_member(id));
create policy memberships_read_peers on public.conversation_members
for select to authenticated using (public.is_conversation_member(conversation_id));
-- No direct INSERT/UPDATE/DELETE policies for memberships or conversations.
-- Membership changes must go through the validated RPC functions below.

create policy messages_read_members on public.messages
for select to authenticated using (public.is_conversation_member(conversation_id));
create policy messages_insert_members on public.messages
for insert to authenticated with check (sender_id = auth.uid() and public.is_conversation_member(conversation_id));
create policy messages_update_own on public.messages
for update to authenticated using (sender_id = auth.uid())
with check (sender_id = auth.uid() and public.is_conversation_member(conversation_id));
create policy receipts_read_conversation on public.message_receipts
for select to authenticated using (
  exists (select 1 from public.messages msg
          join public.conversation_members m on m.conversation_id = msg.conversation_id
          where msg.id = message_id and m.user_id = auth.uid())
);
create policy receipts_insert_self on public.message_receipts
for insert to authenticated with check (user_id = auth.uid());
create policy receipts_update_self on public.message_receipts
for update to authenticated using (user_id = auth.uid())
with check (user_id = auth.uid());

create or replace function public.create_conversation(
  p_member_ids uuid[],
  p_title text default null,
  p_is_group boolean default false
) returns uuid
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_uid uuid := auth.uid();
  v_id uuid := gen_random_uuid();
  v_members uuid[];
  v_count integer;
begin
  if v_uid is null then raise exception 'Authentication required'; end if;
  select array_agg(distinct x) into v_members
  from unnest(coalesce(p_member_ids, array[]::uuid[]) || array[v_uid]) as t(x);
  v_count := coalesce(cardinality(v_members), 0);
  if v_count < 2 then raise exception 'A conversation needs at least two members'; end if;
  if v_count > 100 then raise exception 'A group cannot exceed 100 members'; end if;
  if not p_is_group and v_count <> 2 then raise exception 'Direct chats must have exactly two members'; end if;
  if p_is_group and v_count < 2 then raise exception 'A group needs at least two members'; end if;

  insert into public.conversations(id, title, is_group, created_by)
  values (v_id, nullif(trim(p_title), ''), p_is_group, v_uid);
  insert into public.conversation_members(conversation_id, user_id, role)
  select v_id, member_id, case when member_id = v_uid then 'owner' else 'member' end
  from unnest(v_members) as member_id;
  return v_id;
end;
$$;

create or replace function public.set_group_member_role(
  p_conversation_id uuid,
  p_target_user_id uuid,
  p_new_role text
) returns void
language plpgsql
security definer
set search_path = ''
as $$
declare v_actor_role text;
begin
  if auth.uid() is null then raise exception 'Authentication required'; end if;
  if p_new_role not in ('moderator','member') then raise exception 'Invalid role'; end if;
  select role into v_actor_role from public.conversation_members
   where conversation_id = p_conversation_id and user_id = auth.uid();
  if v_actor_role is distinct from 'owner' then raise exception 'Only the group owner can change moderator roles'; end if;
  update public.conversation_members
     set role = p_new_role
   where conversation_id = p_conversation_id
     and user_id = p_target_user_id and role <> 'owner';
  if not found then raise exception 'Target member not found or cannot be changed'; end if;
end;
$$;

create or replace function public.remove_group_member(
  p_conversation_id uuid,
  p_target_user_id uuid
) returns void
language plpgsql
security definer
set search_path = ''
as $$
declare v_actor_role text; v_target_role text;
begin
  if auth.uid() is null then raise exception 'Authentication required'; end if;
  select role into v_actor_role from public.conversation_members
   where conversation_id = p_conversation_id and user_id = auth.uid();
  select role into v_target_role from public.conversation_members
   where conversation_id = p_conversation_id and user_id = p_target_user_id;
  if v_target_role is null then raise exception 'Member not found'; end if;
  if p_target_user_id = auth.uid() then
    if v_target_role = 'owner' and exists (select 1 from public.conversation_members where conversation_id = p_conversation_id and user_id <> auth.uid()) then
      raise exception 'Transfer ownership before leaving this group';
    end if;
    delete from public.conversation_members
     where conversation_id = p_conversation_id and user_id = auth.uid();
  elsif v_actor_role = 'owner' and v_target_role <> 'owner' then
    delete from public.conversation_members
     where conversation_id = p_conversation_id and user_id = p_target_user_id;
  elsif v_actor_role = 'moderator' and v_target_role = 'member' then
    delete from public.conversation_members
     where conversation_id = p_conversation_id and user_id = p_target_user_id;
  else
    raise exception 'Not allowed to remove this member';
  end if;
end;
$$;

revoke all on function public.create_conversation(uuid[], text, boolean) from public;
revoke all on function public.set_group_member_role(uuid, uuid, text) from public;
revoke all on function public.remove_group_member(uuid, uuid) from public;
grant execute on function public.create_conversation(uuid[], text, boolean) to authenticated;
grant execute on function public.set_group_member_role(uuid, uuid, text) to authenticated;
grant execute on function public.remove_group_member(uuid, uuid) to authenticated;

-- Private bucket for chat attachments. Use paths: conversation_uuid/user_uuid/file_name.
insert into storage.buckets(id, name, public, file_size_limit, allowed_mime_types)
values ('salt-chat-media', 'salt-chat-media', false, 104857600,
        array['image/jpeg','image/png','image/webp','image/gif','video/mp4','video/quicktime',
              'audio/mpeg','audio/mp4','audio/aac','audio/ogg','audio/webm',
              'application/pdf','text/plain','application/zip'])
on conflict (id) do update set
  public = false,
  file_size_limit = excluded.file_size_limit,
  allowed_mime_types = excluded.allowed_mime_types;

drop policy if exists salt_media_read_members on storage.objects;
drop policy if exists salt_media_upload_members on storage.objects;
drop policy if exists salt_media_delete_own on storage.objects;
create policy salt_media_read_members on storage.objects
for select to authenticated using (
  bucket_id = 'salt-chat-media' and exists (
    select 1 from public.conversation_members m
    where m.conversation_id::text = split_part(name, '/', 1)
      and m.user_id = auth.uid()
  )
);
create policy salt_media_upload_members on storage.objects
for insert to authenticated with check (
  bucket_id = 'salt-chat-media'
  and split_part(name, '/', 2) = auth.uid()::text
  and exists (
    select 1 from public.conversation_members m
    where m.conversation_id::text = split_part(name, '/', 1)
      and m.user_id = auth.uid()
  )
);
create policy salt_media_delete_own on storage.objects
for delete to authenticated using (
  bucket_id = 'salt-chat-media'
  and split_part(name, '/', 2) = auth.uid()::text
);

-- Do not expose the service_role key in the Android application.
