-- Enrichissement des profils joueurs et staff MASIA
-- Migration additive : aucune donnée existante supprimée.

ALTER TABLE public.players
    ADD COLUMN IF NOT EXISTS height_cm integer,
    ADD COLUMN IF NOT EXISTS bio text;

ALTER TABLE public.staff
    ADD COLUMN IF NOT EXISTS coached_categories text,
    ADD COLUMN IF NOT EXISTS experience text,
    ADD COLUMN IF NOT EXISTS qualifications text;

-- Contrôle des tailles renseignées
ALTER TABLE public.players
    DROP CONSTRAINT IF EXISTS players_height_cm_check;

ALTER TABLE public.players
    ADD CONSTRAINT players_height_cm_check
    CHECK (height_cm IS NULL OR height_cm BETWEEN 50 AND 250);
