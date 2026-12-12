-- Jalankan sekali di Supabase SQL Editor untuk menyiapkan upload foto profil.
insert into storage.buckets (id, name, public)
values ('profile_images', 'profile_images', true)
on conflict (id) do update set public = true;

drop policy if exists profile_images_insert_own on storage.objects;
create policy profile_images_insert_own on storage.objects
    for insert to authenticated
    with check (
        bucket_id = 'profile_images'
        and split_part(name, '/', 1) = auth.uid()::text
    );

drop policy if exists profile_images_update_own on storage.objects;
create policy profile_images_update_own on storage.objects
    for update to authenticated
    using (
        bucket_id = 'profile_images'
        and split_part(name, '/', 1) = auth.uid()::text
    )
    with check (
        bucket_id = 'profile_images'
        and split_part(name, '/', 1) = auth.uid()::text
    );

drop policy if exists profile_images_delete_own on storage.objects;
create policy profile_images_delete_own on storage.objects
    for delete to authenticated
    using (
        bucket_id = 'profile_images'
        and split_part(name, '/', 1) = auth.uid()::text
    );

-- Diperlukan oleh upload dengan upsert = true dan aman karena hanya membaca file milik sendiri.
drop policy if exists profile_images_select_own on storage.objects;
create policy profile_images_select_own on storage.objects
    for select to authenticated
    using (
        bucket_id = 'profile_images'
        and split_part(name, '/', 1) = auth.uid()::text
    );
