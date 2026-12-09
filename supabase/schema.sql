-- Salt initial schema draft. Apply only in the dedicated Salt Supabase project.
-- Not production-ready; review and test authorization before use.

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

alter table public.profiles enable row level security;
alter table public.conversations enable row level security;
alter table public.conversation_members enable row level security;
alter table public.messages enable row level security;

create policy "profile owner can read own profile" on public.profiles for select using (auth.uid() = id);
create policy "profile owner can insert own profile" on public.profiles for insert with check (auth.uid() = id);
create policy "profile owner can update own profile" on public.profiles for update using (auth.uid() = id) with check (auth.uid() = id);

create policy "members can read their conversations" on public.conversations for select using (
  exists (select 1 from public.conversation_members m where m.conversation_id = id and m.user_id = auth.uid())
);
create policy "authenticated users can create conversations" on public.conversations for insert with check (auth.uid() = created_by);

create policy "members can read membership" on public.conversation_members for select using (
  exists (select 1 from public.conversation_members m where m.conversation_id = conversation_id and m.user_id = auth.uid())
);
create policy "creator can add initial members" on public.conversation_members for insert with check (
  exists (select 1 from public.conversations c where c.id = conversation_id and c.created_by = auth.uid())
);

create policy "members can read messages" on public.messages for select using (
  exists (select 1 from public.conversation_members m where m.conversation_id = conversation_id and m.user_id = auth.uid())
);
create policy "members can send messages as themselves" on public.messages for insert with check (
  auth.uid() = sender_id and exists (
    select 1 from public.conversation_members m where m.conversation_id = conversation_id and m.user_id = auth.uid()
  )
);
create policy "senders can edit own messages" on public.messages for update using (auth.uid() = sender_id) with check (auth.uid() = sender_id);

-- IMPORTANT: membership insertion and conversation creation must be hardened with
-- transactional server-side functions. Add delete policies only after product behavior
-- is defined. Never expose service-role credentials to the client.
