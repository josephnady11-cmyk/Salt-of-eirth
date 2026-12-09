# Salt Android

Independent Android application scaffold for **Salt**. This repository is separate from MEZO MEE.

## Current implementation status

This is an early Android source scaffold, not a release-ready messaging service. It includes a Compose UI preview for sign-in, chat list, conversation, search, groups, and profile. The current screens use local sample data; authentication, messaging, uploads, notifications, and calls are not connected yet.

## Android project

- Package: `com.saltofearth.salt`
- Language: Kotlin
- UI: Jetpack Compose + Material 3
- Minimum Android: API 24

Open the repository as an existing project in Android Studio and allow Gradle to sync.

## Backend plan (Salt-only Supabase project)

The `supabase/schema.sql` file is an initial schema draft only. Review and test it in a dedicated Salt Supabase project before use. Never put a Supabase service-role key or OAuth client secret in the Android app or repository. Use Supabase Auth, least-privilege Row Level Security, private Storage buckets, and server-side functions for privileged operations.

## Planned milestones

1. Configure Google sign-in through Supabase Auth.
2. Implement profiles, direct/group conversations, membership checks, and realtime messaging.
3. Add private media and voice-note uploads with strict Storage policies.
4. Add push notifications through a trusted server-side component.
5. Add audio/video calling using a maintained WebRTC solution and a signaling service.
6. Add moderation, blocking/reporting, rate limits, backup, privacy review, and release testing.

## Security note

Do not treat this scaffold or its draft SQL policies as production-secure. Complete a security review and test authorization boundaries before storing real user data.