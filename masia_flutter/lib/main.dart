import 'package:flutter/material.dart';

const Color masiaBlack = Color(0xFF0D0E11);
const Color masiaSurface = Color(0xFF1D1F25);
const Color masiaGold = Color(0xFFFFD600);

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const MasiaApp());
}

class MasiaApp extends StatelessWidget {
  const MasiaApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'MASIA ACADÉMIE KARA',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        brightness: Brightness.dark,
        scaffoldBackgroundColor: masiaBlack,
        colorScheme: ColorScheme.fromSeed(
          seedColor: masiaGold,
          brightness: Brightness.dark,
          surface: masiaBlack,
        ),
        useMaterial3: true,
        fontFamily: 'Roboto',
      ),
      home: const MasiaHome(),
    );
  }
}

class MasiaHome extends StatefulWidget {
  const MasiaHome({super.key});

  @override
  State<MasiaHome> createState() => _MasiaHomeState();
}

class _MasiaHomeState extends State<MasiaHome> {
  int selectedIndex = 0;

  static const destinations = [
    _Destination(Icons.home_rounded, 'Accueil'),
    _Destination(Icons.groups_rounded, 'Académie'),
    _Destination(Icons.play_circle_rounded, 'MASIA TV'),
    _Destination(Icons.emoji_events_rounded, 'Palmarès'),
    _Destination(Icons.menu_rounded, 'Menu'),
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        bottom: false,
        child: IndexedStack(
          index: selectedIndex,
          children: const [
            _HomePage(),
            _PlaceholderPage(
              icon: Icons.groups_rounded,
              title: 'NOTRE ACADÉMIE',
              description: 'Découvrez nos équipes, nos joueurs et notre staff.',
            ),
            _PlaceholderPage(
              icon: Icons.play_circle_rounded,
              title: 'MASIA TV',
              description: 'Les images et les vidéos de la vie de MASIA FC.',
            ),
            _PlaceholderPage(
              icon: Icons.emoji_events_rounded,
              title: 'NOTRE PALMARÈS',
              description: 'Les trophées et les distinctions de notre académie.',
            ),
            _PlaceholderPage(
              icon: Icons.menu_rounded,
              title: 'MENU',
              description: 'Retrouvez toutes les informations de MASIA FC.',
            ),
          ],
        ),
      ),
      bottomNavigationBar: _FloatingNavigation(
        destinations: destinations,
        selectedIndex: selectedIndex,
        onSelected: (index) {
          setState(() => selectedIndex = index);
        },
      ),
    );
  }
}

class _Destination {
  final IconData icon;
  final String label;

  const _Destination(this.icon, this.label);
}

class _FloatingNavigation extends StatelessWidget {
  final List<_Destination> destinations;
  final int selectedIndex;
  final ValueChanged<int> onSelected;

  const _FloatingNavigation({
    required this.destinations,
    required this.selectedIndex,
    required this.onSelected,
  });

  @override
  Widget build(BuildContext context) {
    return SafeArea(
      top: false,
      child: Padding(
        padding: const EdgeInsets.fromLTRB(10, 8, 10, 9),
        child: Container(
          padding: const EdgeInsets.symmetric(vertical: 10, horizontal: 5),
          decoration: BoxDecoration(
            color: const Color(0xFF1B1D22),
            borderRadius: BorderRadius.circular(25),
            border: Border.all(color: const Color(0xFF34363D)),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withValues(alpha: 0.35),
                blurRadius: 22,
                offset: const Offset(0, 7),
              ),
            ],
          ),
          child: Row(
            children: List.generate(destinations.length, (index) {
              final item = destinations[index];
              final active = index == selectedIndex;

              return Expanded(
                child: Semantics(
                  button: true,
                  selected: active,
                  label: item.label,
                  child: InkWell(
                    borderRadius: BorderRadius.circular(24),
                    onTap: () => onSelected(index),
                    child: AnimatedContainer(
                      duration: const Duration(milliseconds: 260),
                      curve: Curves.easeOutCubic,
                      padding: const EdgeInsets.symmetric(vertical: 2),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          AnimatedContainer(
                            duration: const Duration(milliseconds: 260),
                            curve: Curves.easeOutBack,
                            width: active ? 47 : 43,
                            height: active ? 47 : 43,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              color: active
                                  ? masiaGold
                                  : const Color(0xFF303239),
                              boxShadow: active
                                  ? [
                                      BoxShadow(
                                        color: masiaGold.withValues(alpha: 0.24),
                                        blurRadius: 13,
                                        spreadRadius: 1,
                                      ),
                                    ]
                                  : [],
                            ),
                            child: Icon(
                              item.icon,
                              color: active
                                  ? const Color(0xFF111111)
                                  : const Color(0xFFD0D0D0),
                              size: 23,
                            ),
                          ),
                          const SizedBox(height: 5),
                          AnimatedDefaultTextStyle(
                            duration: const Duration(milliseconds: 200),
                            style: TextStyle(
                              fontSize: 9.5,
                              fontWeight:
                                  active ? FontWeight.w700 : FontWeight.w500,
                              color: active
                                  ? masiaGold
                                  : const Color(0xFFB9BBC2),
                            ),
                            child: Text(
                              item.label,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              );
            }),
          ),
        ),
      ),
    );
  }
}

class _HomePage extends StatelessWidget {
  const _HomePage();

  @override
  Widget build(BuildContext context) {
    return CustomScrollView(
      physics: const BouncingScrollPhysics(),
      slivers: [
        SliverPadding(
          padding: const EdgeInsets.fromLTRB(20, 15, 20, 28),
          sliver: SliverList(
            delegate: SliverChildListDelegate([
              Row(
                children: [
                  Container(
                    width: 43,
                    height: 43,
                    decoration: BoxDecoration(
                      color: masiaGold,
                      borderRadius: BorderRadius.circular(13),
                    ),
                    alignment: Alignment.center,
                    child: const Text(
                      'M',
                      style: TextStyle(
                        color: masiaBlack,
                        fontSize: 27,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                  ),
                  const SizedBox(width: 11),
                  const Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          'MASIA FC',
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w900,
                            letterSpacing: 1.2,
                          ),
                        ),
                        Text(
                          'ACADÉMIE KARA',
                          style: TextStyle(
                            color: Colors.white60,
                            fontSize: 10,
                            letterSpacing: 2,
                          ),
                        ),
                      ],
                    ),
                  ),
                  IconButton(
                    onPressed: () {},
                    icon: const Icon(Icons.account_circle_outlined),
                    iconSize: 29,
                  ),
                ],
              ),
              const SizedBox(height: 27),
              Container(
                width: double.infinity,
                height: 310,
                clipBehavior: Clip.antiAlias,
                decoration: BoxDecoration(
                  borderRadius: BorderRadius.circular(24),
                  border: Border.all(color: const Color(0xFF454047)),
                  boxShadow: [
                    BoxShadow(
                      color: Colors.black.withValues(alpha: 0.35),
                      blurRadius: 22,
                      offset: const Offset(0, 9),
                    ),
                  ],
                ),
                child: Stack(
                  fit: StackFit.expand,
                  children: [
                    Image.asset(
                      'assets/images/masia_logo.webp',
                      fit: BoxFit.cover,
                      alignment: Alignment.center,
                    ),
                    DecoratedBox(
                      decoration: BoxDecoration(
                        gradient: LinearGradient(
                          begin: Alignment.topCenter,
                          end: Alignment.bottomCenter,
                          colors: [
                            Colors.black.withValues(alpha: 0.28),
                            Colors.black.withValues(alpha: 0.48),
                            Colors.black.withValues(alpha: 0.88),
                          ],
                          stops: const [0.0, 0.42, 1.0],
                        ),
                      ),
                    ),
                    Padding(
                      padding: const EdgeInsets.all(20),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisAlignment: MainAxisAlignment.end,
                        children: [
                          const Text(
                            'BIENVENUE À MASIA FC',
                            style: TextStyle(
                              color: masiaGold,
                              fontSize: 11,
                              fontWeight: FontWeight.w900,
                              letterSpacing: 1.8,
                            ),
                          ),
                          const SizedBox(height: 13),
                          const FittedBox(
                            fit: BoxFit.scaleDown,
                            alignment: Alignment.centerLeft,
                            child: Text(
                              'FORMER LES TALENTS.',
                              style: TextStyle(
                                color: Colors.white,
                                fontSize: 27,
                                fontWeight: FontWeight.w900,
                              ),
                            ),
                          ),
                          const FittedBox(
                            fit: BoxFit.scaleDown,
                            alignment: Alignment.centerLeft,
                            child: Text(
                              'CONSTRUIRE L’AVENIR.',
                              style: TextStyle(
                                color: masiaGold,
                                fontSize: 27,
                                fontWeight: FontWeight.w900,
                              ),
                            ),
                          ),
                          const SizedBox(height: 13),
                          const Text(
                            'RIGUEUR • SOUMISSION • COURAGE',
                            style: TextStyle(
                              color: Colors.white,
                              fontSize: 10,
                              fontWeight: FontWeight.w800,
                              letterSpacing: 0.7,
                            ),
                          ),
                          const SizedBox(height: 17),
                          FilledButton(
                            style: FilledButton.styleFrom(
                              backgroundColor: masiaGold,
                              foregroundColor: masiaBlack,
                              minimumSize: const Size(150, 46),
                              shape: RoundedRectangleBorder(
                                borderRadius: BorderRadius.circular(12),
                              ),
                            ),
                            onPressed: () {},
                            child: const Text(
                              'Découvrir MASIA',
                              style: TextStyle(fontWeight: FontWeight.bold),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 29),
              const Text(
                'L’ESPRIT MASIA',
                style: TextStyle(
                  color: Colors.white,
                  fontSize: 19,
                  fontWeight: FontWeight.w900,
                  letterSpacing: 0.5,
                ),
              ),
              const SizedBox(height: 7),
              const Text(
                'Former aujourd’hui les talents de demain.',
                style: TextStyle(color: Colors.white60, fontSize: 13),
              ),
              const SizedBox(height: 19),
              Row(
                children: [
                  _StatCard(value: '2018', label: 'FONDATION'),
                  const SizedBox(width: 10),
                  _StatCard(value: 'KARA', label: 'TOGO'),
                  const SizedBox(width: 10),
                  _StatCard(value: 'U9–U20', label: 'FORMATION'),
                ],
              ),
              const SizedBox(height: 28),
              const Text(
                'BIENTÔT SUR MASIA',
                style: TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.w900,
                ),
              ),
              const SizedBox(height: 12),
              _FeatureTile(
                icon: Icons.newspaper_rounded,
                title: 'Dernières actualités',
                subtitle: 'Toute la vie de notre académie.',
              ),
              const SizedBox(height: 10),
              _FeatureTile(
                icon: Icons.sports_soccer_rounded,
                title: 'Matchs et événements',
                subtitle: 'Suivez les rendez-vous de nos équipes.',
              ),
              const SizedBox(height: 10),
              _FeatureTile(
                icon: Icons.play_circle_outline_rounded,
                title: 'MASIA TV',
                subtitle: 'Revivez les meilleurs moments.',
              ),
              const SizedBox(height: 25),
              const Center(
                child: Text(
                  'MASIA FC • KARA – TOGO © 2018–2026',
                  style: TextStyle(color: Colors.white38, fontSize: 10),
                ),
              ),
            ]),
          ),
        ),
      ],
    );
  }
}

class _StatCard extends StatelessWidget {
  final String value;
  final String label;

  const _StatCard({required this.value, required this.label});

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Container(
        padding: const EdgeInsets.symmetric(vertical: 15, horizontal: 5),
        decoration: BoxDecoration(
          color: masiaSurface,
          borderRadius: BorderRadius.circular(15),
          border: Border.all(color: const Color(0xFF34363D)),
        ),
        child: Column(
          children: [
            FittedBox(
              child: Text(
                value,
                style: const TextStyle(
                  color: masiaGold,
                  fontWeight: FontWeight.w900,
                  fontSize: 19,
                ),
              ),
            ),
            const SizedBox(height: 5),
            Text(
              label,
              style: const TextStyle(
                color: Colors.white60,
                fontSize: 8,
                letterSpacing: 0.5,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _FeatureTile extends StatelessWidget {
  final IconData icon;
  final String title;
  final String subtitle;

  const _FeatureTile({
    required this.icon,
    required this.title,
    required this.subtitle,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(15),
      decoration: BoxDecoration(
        color: masiaSurface,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: const Color(0xFF34363D)),
      ),
      child: Row(
        children: [
          Container(
            width: 43,
            height: 43,
            decoration: BoxDecoration(
              color: masiaGold.withValues(alpha: 0.12),
              borderRadius: BorderRadius.circular(13),
            ),
            child: Icon(icon, color: masiaGold),
          ),
          const SizedBox(width: 13),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  style: const TextStyle(fontWeight: FontWeight.bold),
                ),
                const SizedBox(height: 4),
                Text(
                  subtitle,
                  style: const TextStyle(
                    color: Colors.white60,
                    fontSize: 11,
                  ),
                ),
              ],
            ),
          ),
          const Icon(Icons.arrow_forward_ios_rounded,
              color: Colors.white38, size: 15),
        ],
      ),
    );
  }
}

class _PlaceholderPage extends StatelessWidget {
  final IconData icon;
  final String title;
  final String description;

  const _PlaceholderPage({
    required this.icon,
    required this.title,
    required this.description,
  });

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(30),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, color: masiaGold, size: 55),
            const SizedBox(height: 20),
            Text(
              title,
              textAlign: TextAlign.center,
              style: const TextStyle(
                fontSize: 22,
                fontWeight: FontWeight.w900,
              ),
            ),
            const SizedBox(height: 10),
            Text(
              description,
              textAlign: TextAlign.center,
              style: const TextStyle(color: Colors.white60),
            ),
            const SizedBox(height: 20),
            const Text(
              'Cette section sera développée dans les prochaines étapes.',
              textAlign: TextAlign.center,
              style: TextStyle(color: masiaGold, fontSize: 12),
            ),
          ],
        ),
      ),
    );
  }
}
