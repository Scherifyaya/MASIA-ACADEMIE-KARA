-- MASIA ACADEMIE KARA
-- Securite des profils, matchs et evenements

DROP POLICY IF EXISTS profile_update_self ON public.profiles;

CREATE TABLE IF NOT EXISTS public.matches (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 home_team text NOT NULL,
 away_team text NOT NULL,
 competition text,
 match_date timestamptz NOT NULL,
 venue text,
 status text NOT NULL DEFAULT 'UPCOMING'
 CHECK (status IN ('UPCOMING','LIVE','COMPLETED','CANCELLED')),
 home_score integer CHECK (home_score IS NULL OR home_score >= 0),
 away_score integer CHECK (away_score IS NULL OR away_score >= 0),
 summary text,
 published boolean NOT NULL DEFAULT false,
 created_at timestamptz NOT NULL DEFAULT now(),
 updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.events (
 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
 title text NOT NULL,
 description text,
 event_date timestamptz NOT NULL,
 location text,
 image_url text,
 published boolean NOT NULL DEFAULT false,
 created_at timestamptz NOT NULL DEFAULT now(),
 updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS trigger
LANGUAGE plpgsql
SET search_path = ''
AS $$
BEGIN
 NEW.updated_at = now();
 RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS matches_set_updated_at ON public.matches;
CREATE TRIGGER matches_set_updated_at
BEFORE UPDATE ON public.matches
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

DROP TRIGGER IF EXISTS events_set_updated_at ON public.events;
CREATE TRIGGER events_set_updated_at
BEFORE UPDATE ON public.events
FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

ALTER TABLE public.matches ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.events ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS matches_public_read ON public.matches;
CREATE POLICY matches_public_read
ON public.matches FOR SELECT TO anon, authenticated
USING (published = true OR public.is_academy_admin());

DROP POLICY IF EXISTS events_public_read ON public.events;
CREATE POLICY events_public_read
ON public.events FOR SELECT TO anon, authenticated
USING (published = true OR public.is_academy_admin());

DROP POLICY IF EXISTS matches_admin_all ON public.matches;
CREATE POLICY matches_admin_all
ON public.matches FOR ALL TO authenticated
USING (public.is_academy_admin())
WITH CHECK (public.is_academy_admin());

DROP POLICY IF EXISTS events_admin_all ON public.events;
CREATE POLICY events_admin_all
ON public.events FOR ALL TO authenticated
USING (public.is_academy_admin())
WITH CHECK (public.is_academy_admin());

GRANT SELECT ON public.matches, public.events TO anon, authenticated;
GRANT INSERT, UPDATE, DELETE ON public.matches, public.events TO authenticated;

CREATE INDEX IF NOT EXISTS matches_date_idx
ON public.matches (match_date DESC);

CREATE INDEX IF NOT EXISTS matches_published_idx
ON public.matches (published, match_date DESC);

CREATE INDEX IF NOT EXISTS events_date_idx
ON public.events (event_date DESC);

CREATE INDEX IF NOT EXISTS events_published_idx
ON public.events (published, event_date DESC);
