-- Stockage officiel des photos et videos MASIA
insert into storage.buckets (
    id,
    name,
    public,
    file_size_limit,
    allowed_mime_types
)
values (
    'masia-media',
    'masia-media',
    true,
    104857600,
    array[
        'image/jpeg',
        'image/png',
        'image/webp',
        'image/gif',
        'video/mp4',
        'video/webm',
        'video/quicktime'
    ]
)
on conflict (id) do update set
    public = true,
    file_size_limit = 104857600,
    allowed_mime_types = excluded.allowed_mime_types;

-- Seuls les administrateurs actifs peuvent envoyer des fichiers
drop policy if exists masia_media_admin_insert on storage.objects;

create policy masia_media_admin_insert
on storage.objects
for insert
to authenticated
with check (
    bucket_id = 'masia-media'
    and public.is_academy_admin()
);

-- Les administrateurs peuvent consulter les fichiers du bucket
drop policy if exists masia_media_admin_select on storage.objects;

create policy masia_media_admin_select
on storage.objects
for select
to authenticated
using (
    bucket_id = 'masia-media'
    and public.is_academy_admin()
);

-- Les administrateurs peuvent modifier les fichiers
drop policy if exists masia_media_admin_update on storage.objects;

create policy masia_media_admin_update
on storage.objects
for update
to authenticated
using (
    bucket_id = 'masia-media'
    and public.is_academy_admin()
)
with check (
    bucket_id = 'masia-media'
    and public.is_academy_admin()
);

-- Les administrateurs peuvent supprimer les fichiers
drop policy if exists masia_media_admin_delete on storage.objects;

create policy masia_media_admin_delete
on storage.objects
for delete
to authenticated
using (
    bucket_id = 'masia-media'
    and public.is_academy_admin()
);
