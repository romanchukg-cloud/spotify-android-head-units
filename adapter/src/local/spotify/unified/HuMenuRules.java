package local.spotify.unified;
/** Decisions of the track menu and the narrow page's bar, free of Android classes so tests/menu can check them. */
final class HuMenuRules {
 private HuMenuRules(){}
 /** Whether the pinned bar shows, from the bottom edge of the header's buttons in the list: not while any of them is in view. */
 static boolean barShows(int buttonsBottom){return buttonsBottom<0;}
}
