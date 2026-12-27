package local.spotify.unified;
/** Decisions of the track menu and the narrow page's bar, free of Android classes so tests/menu can check them. */
final class HuMenuRules {
 private HuMenuRules(){}
 /**
  * Whether a like shown for one track may still be sent. The session's action works on whatever plays
  * now, so both the track and the action (add or remove) must be the ones the menu showed.
  */
 static boolean likeApplies(String shownTrack,String shownAction,String track,String action){
  return shownTrack!=null && shownAction!=null && shownTrack.equals(track) && shownAction.equals(action);
 }
 /** Whether a page takes a title from the backend: a real one, while it has none; a late or empty answer changes nothing. */
 static boolean takesTitle(String shown,String answer){return shown.isEmpty() && answer!=null && !answer.isEmpty();}
 /** Whether the pinned bar shows, from the bottom edge of the header's buttons in the list: not while any of them is in view. */
 static boolean barShows(int buttonsBottom){return buttonsBottom<0;}
}
