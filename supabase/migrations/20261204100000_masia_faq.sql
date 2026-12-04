BEGIN;

CREATE TABLE IF NOT EXISTS public.faq (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    question text NOT NULL UNIQUE,
    reponse text NOT NULL,
    ordre integer NOT NULL DEFAULT 0 CHECK (ordre >= 0),
    created_at timestamptz NOT NULL DEFAULT now()
);

ALTER TABLE public.faq ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS faq_public_read ON public.faq;
CREATE POLICY faq_public_read ON public.faq
    FOR SELECT TO anon, authenticated
    USING (true);

DROP POLICY IF EXISTS faq_admin ON public.faq;
CREATE POLICY faq_admin ON public.faq
    FOR ALL TO authenticated
    USING (public.is_academy_admin())
    WITH CHECK (public.is_academy_admin());

GRANT SELECT ON public.faq TO anon, authenticated;
GRANT INSERT, UPDATE, DELETE ON public.faq TO authenticated;

INSERT INTO public.faq (question, reponse, ordre) VALUES
('Où se trouve l''académie ?',
 'Masia FC Kara est basée à Kara, dans la préfecture de la Kozah, au Togo.', 1),
('Quelle est la philosophie de l''académie ?',
 'Le projet s''inspire de la philosophie de formation du FC Barcelone : accent sur la technique, le jeu collectif et la formation des jeunes à la base.', 2),
('Quelles catégories de jeunes accueillez-vous ?',
 'Nous formons des jeunes footballeurs dans les catégories U13, U15, U17 et U19, selon les compétitions.', 3),
('Dans quelles compétitions jouez-vous ?',
 'Nous sommes actifs dans les compétitions locales de Kara et de la Kozah, ainsi que dans les tournois et championnats nationaux d''académies au Togo.', 4),
('Quels sont vos principaux résultats ?',
 'En avril 2023, nous avons remporté la finale U13 de la Coupe de l''indépendance, organisée par le District Préfectoral de Football de la Kozah, avec plusieurs distinctions individuelles.', 5),
('À quels tournois avez-vous participé ?',
 'Tournoi Made in Togo U17 (Lomé, juillet 2023), Tournoi de la jeunesse U17 – Trophée Sergio Sport (Lomé, août 2024), Tournoi International de Football des Evala (Kara, U17) et d''autres tournois U15 et U17 au Togo.', 6),
('Participez-vous à la Ligue Majeure des Académies ?',
 'Oui. Pour la saison 2025-2026, nous avons intégré la Ligue Majeure des Académies (LMA), le championnat des centres de formation togolais, avec des déplacements dans le sud du pays.', 7),
('Comment inscrire mon enfant ?',
 'Contactez l''académie via la section Contact de l''application pour connaître les modalités d''inscription et de détection.', 8)
ON CONFLICT (question) DO NOTHING;

COMMIT;
