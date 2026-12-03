-- Supprimer les deux politiques de lecture redondantes
drop policy if exists academy_info_admin_all
on public.academy_info;

drop policy if exists academy_info_public_read
on public.academy_info;

-- Lecture publique
create policy academy_info_public_read
on public.academy_info
for select
to anon, authenticated
using (true);

-- Modification réservée aux administrateurs
create policy academy_info_admin_update
on public.academy_info
for update
to authenticated
using (public.is_academy_admin())
with check (public.is_academy_admin());
