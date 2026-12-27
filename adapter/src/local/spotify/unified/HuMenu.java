package local.spotify.unified;
import android.app.Dialog;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaBrowserCompat.MediaItem;
import android.view.*;
import android.widget.*;
import java.util.*;
/**
 * The track menu, a dialog like the device menu: save to Liked Songs (the playing track only, the
 * session's own action), go to the artist (a choice when there are several) or the album, song radio
 * and the devices. Opened by a long press on a track row (the queue too) or by the ⋮. An entry
 * appears only when the data for it is on hand, so a row never offers a link it cannot follow.
 */
final class HuMenu {
 private HuMenu(){}
 /** What the menu is about; a null link means the entry is left out. */
 static final class Track {
  final String uri,title,artists,icon,artistUri,albumUri,albumTitle;final boolean playing;
  Track(String uri,String title,String artists,String icon,String artistUri,String albumUri,String albumTitle,boolean playing){
   this.uri=uri;this.title=title;this.artists=artists;this.icon=icon;this.artistUri=artistUri;this.albumUri=albumUri;this.albumTitle=albumTitle;this.playing=playing;
  }
  static Track playing(HuSession s){
   return new Track(s.trackUri(),s.title()==null?"":s.title(),s.artist()==null?"":s.artist(),s.art(),s.artistUri(),s.albumUri(),s.album(),true);
  }
  /** A row of the queue, or null for what has no artist or album to go to (an episode). */
  static Track of(HuSession s,android.support.v4.media.MediaDescriptionCompat d,boolean playing){
   if(playing)return playing(s);
   String uri=d==null?null:HuBrowse.uri(d.getMediaId());if(uri!=null && uri.startsWith("spotify:episode:"))return null;
   android.os.Bundle e=d==null?null:d.getExtras();
   return d==null?null:new Track(uri,d.getTitle()==null?"":d.getTitle().toString(),d.getSubtitle()==null?"":d.getSubtitle().toString(),d.getIconUri()==null?null:d.getIconUri().toString(),e==null?null:e.getString("com.spotify.music.extra.ARTIST_URI"),e==null?null:e.getString("com.spotify.music.extra.ALBUM_URI"),null,false);
  }
  static Track of(android.content.Context c,MediaItem i){
   android.os.Bundle e=i.getDescription()==null?null:i.getDescription().getExtras();
   return new Track(HuBrowse.uri(HuBrowse.id(i)),HuBrowse.title(i),HuBrowse.artists(c,i),HuBrowse.icon(i),e==null?null:e.getString("com.spotify.music.extra.ARTIST_URI"),e==null?null:e.getString("com.spotify.music.extra.ALBUM_URI"),null,false);
  }
  /** The parts of the artist line; several parts may still be one artist (HuArtists). */
  List<String> names(){return HuArtists.split(artists);}
 }
 private static final class Entry {
  final String icon,label;final boolean more;final Runnable run;
  /** Whether the entry still applies, checked as the session changes; null when it always does. */
  final java.util.function.BooleanSupplier applies;
  Entry(String icon,String label,boolean more,Runnable run){this(icon,label,more,run,null);}
  Entry(String icon,String label,boolean more,Runnable run,java.util.function.BooleanSupplier applies){this.icon=icon;this.label=label;this.more=more;this.run=run;this.applies=applies;}
 }

 static void show(HuUi ui,Track t){
  HuSession session=HuSession.get(ui.activity);
  if(ui.activity instanceof HuPlayerActivity)((HuPlayerActivity)ui.activity).cancelLookup();
  Dialog dialog=dialog(ui);
  LinearLayout card=new LinearLayout(ui.activity);card.setOrientation(LinearLayout.VERTICAL);card.setBackground(HuUi.round(ui.card,ui.dp(22)));card.setPadding(ui.dp(16),ui.dp(20),ui.dp(16),ui.dp(12));
  card.addView(header(ui,t));
  LinearLayout rows=new LinearLayout(ui.activity);rows.setOrientation(LinearLayout.VERTICAL);rows.setPadding(0,ui.dp(8),0,0);card.addView(rows);
  fill(ui,rows,entries(ui,session,t,dialog));
  present(ui,dialog,card);
  dialog.show();
 }
 private static Dialog dialog(HuUi ui){
  Dialog d=new Dialog(ui.activity);d.requestWindowFeature(Window.FEATURE_NO_TITLE);
  return d;
 }
 /** Shows a card in the dialog. The window takes its width only after its content is set. */
 private static void present(HuUi ui,Dialog d,View card){
  ScrollView scroll=new ScrollView(ui.activity);scroll.addView(card);d.setContentView(scroll);
  Window w=d.getWindow();if(w!=null){w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));w.setLayout(Math.min(ui.dp(520),ui.activity.getResources().getDisplayMetrics().widthPixels-ui.dp(32)),ViewGroup.LayoutParams.WRAP_CONTENT);}
 }
 /** Opens the track's artist: the page for the artist link, a search by name without one, a choice first for several artists. */
 static void goToArtist(HuUi ui,Track t){
  if(!(ui.activity instanceof HuPlayerActivity))return;
  HuPlayerActivity page=(HuPlayerActivity)ui.activity;List<String> names=t.names();page.cancelLookup();
  if(names.size()>1){Dialog d=dialog(ui);pickArtist(ui,t,names,d,page);d.show();}
  else openArtist(page,t,names);
 }
 /** The only artist of the track: the page its link names, or the one found by name. */
 private static void openArtist(HuPlayerActivity page,Track t,List<String> names){
  if(t.artistUri!=null)page.openPage(t.artistUri,names.isEmpty()?"":names.get(0),null);else if(!names.isEmpty())page.openArtistByName(names.get(0));
 }
 private static View header(HuUi ui,Track t){
  LinearLayout h=new LinearLayout(ui.activity);h.setGravity(Gravity.CENTER_VERTICAL);h.setPaddingRelative(ui.dp(8),0,ui.dp(8),ui.dp(4));
  HuUi.Cover cover=new HuUi.Cover(ui,ui.dp(6));LinearLayout.LayoutParams c=new LinearLayout.LayoutParams(ui.dp(56),ui.dp(56));h.addView(cover,c);
  if(t.icon!=null)HuCovers.into(cover,t.icon,ui.dp(56));
  LinearLayout texts=new LinearLayout(ui.activity);texts.setOrientation(LinearLayout.VERTICAL);texts.setPaddingRelative(ui.dp(14),0,0,0);
  TextView title=ui.label(t.title,19,ui.text,true);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);
  TextView artists=ui.label(t.artists,15,ui.secondary,false);artists.setSingleLine(true);artists.setEllipsize(android.text.TextUtils.TruncateAt.END);
  texts.addView(title);texts.addView(artists);h.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
  return h;
 }
 /** The entries for this track; artist and album only where a link or a name to search is on hand. */
 private static List<Entry> entries(HuUi ui,HuSession session,Track t,Dialog dialog){
  List<Entry> e=new ArrayList<>();
  HuPlayerActivity page=ui.activity instanceof HuPlayerActivity?(HuPlayerActivity)ui.activity:null;
  android.support.v4.media.session.PlaybackStateCompat.CustomAction like=t.playing?session.like():null;
  if(like!=null){
   // The music can move on while the menu is open: the like is for the track the menu shows only.
   java.util.function.BooleanSupplier applies=()->HuMenuRules.likeApplies(t.uri,like.getAction(),session.trackUri(),session.like()==null?null:session.like().getAction());
   e.add(new Entry(session.liked()?"encore_icon_heart_active_24":"encore_icon_heart_24",like.getName().toString(),false,()->{if(applies.getAsBoolean())session.send(session.like());dialog.dismiss();},applies));
  }
  List<String> names=t.names();
  if(page!=null && (t.artistUri!=null || !names.isEmpty())){
   boolean several=names.size()>1;
   e.add(new Entry("encore_icon_artist_24",text("go_artist"),several,()->{
    if(several){pickArtist(ui,t,names,dialog,page);return;}
    dialog.dismiss();openArtist(page,t,names);
   }));
  }
  if(page!=null && t.albumUri!=null)e.add(new Entry("encore_icon_album_24",text("go_album"),false,()->{dialog.dismiss();page.openPage(t.albumUri,t.albumTitle==null?"":t.albumTitle,null);}));
  if(t.uri!=null && t.uri.startsWith("spotify:track:"))e.add(new Entry("encore_icon_radio_24",HuText.get("song_radio"),false,()->{dialog.dismiss();session.playUri("spotify:station:track:"+t.uri.substring("spotify:track:".length()));}));
  if(t.playing)e.add(new Entry("encore_icon_connect_to_devices_24",HuText.get("devices"),false,()->{dialog.dismiss();HuConnect.menu(ui);}));
  return e;
 }
 /**
  * Several artists: the first is the one the track's artist link names; the others are found by name.
  * Names with a comma of their own are put together first, which may leave a single artist.
  */
 private static void pickArtist(HuUi ui,Track t,List<String> parts,Dialog dialog,HuPlayerActivity page){
  LinearLayout card=new LinearLayout(ui.activity);card.setOrientation(LinearLayout.VERTICAL);card.setBackground(HuUi.round(ui.card,ui.dp(22)));card.setPadding(ui.dp(16),ui.dp(20),ui.dp(16),ui.dp(12));
  card.addView(ui.label(text("choose_artist"),22,ui.text,true));
  LinearLayout rows=new LinearLayout(ui.activity);rows.setOrientation(LinearLayout.VERTICAL);rows.setPadding(0,ui.dp(8),0,0);card.addView(rows);
  TextView loading=ui.label(HuText.get("loading"),18,ui.secondary,false);loading.setPadding(ui.dp(12),ui.dp(12),ui.dp(12),ui.dp(12));rows.addView(loading);
  present(ui,dialog,card);
  boolean[] closed={false};dialog.setOnDismissListener(d->closed[0]=true);
  artists(HuSession.get(ui.activity),parts,names->{
   if(closed[0])return;
   if(names.size()==1){dialog.dismiss();openArtist(page,t,names);return;}
   List<Entry> list=new ArrayList<>();
   for(int i=0;i<names.size();i++){
    final int n=i;list.add(new Entry("encore_icon_artist_24",names.get(i),false,()->{dialog.dismiss();if(n==0 && t.artistUri!=null)page.openPage(t.artistUri,names.get(0),null);else page.openSearch(names.get(n));}));
   }
   fill(ui,rows,list);
  });
 }
 /** The artists of a split line: searches the joined parts one after another, for two seconds at most. */
 private static void artists(HuSession session,List<String> parts,java.util.function.Consumer<List<String>> done){
  android.os.Handler main=new android.os.Handler(android.os.Looper.getMainLooper());Iterator<String> next=HuArtists.candidates(parts).iterator();
  Set<String> known=new HashSet<>();boolean[] over={false},answered={true};
  Runnable finish=()->{if(over[0])return;over[0]=true;done.accept(HuArtists.choices(parts,known,answered[0]));};
  Runnable late=()->{answered[0]=false;finish.run();};main.postDelayed(late,2000);
  Runnable[] step={null};
  step[0]=()->{
   if(over[0])return;
   if(!next.hasNext()){main.removeCallbacks(late);finish.run();return;}
   session.search(next.next(),items->{
    // An error comes as no results at all.
    if(items.isEmpty())answered[0]=false;
    for(MediaBrowserCompat.MediaItem i:items)if(HuBrowse.artist(i))known.add(HuArtists.key(HuBrowse.title(i)));
    step[0].run();
   });
  };
  step[0].run();
 }
 private static void fill(HuUi ui,LinearLayout rows,List<Entry> list){
  rows.removeAllViews();
  for(Entry e:list){
   LinearLayout r=new LinearLayout(ui.activity);r.setGravity(Gravity.CENTER_VERTICAL);r.setMinimumHeight(ui.dp(72));r.setPadding(ui.dp(12),ui.dp(8),ui.dp(12),ui.dp(8));r.setBackground(ui.pressable(0x00000000,ui.dp(14)));
   ImageView i=new ImageView(ui.activity);i.setImageDrawable(HuControls.icon(ui.activity,e.icon,ui.text));r.addView(i,new LinearLayout.LayoutParams(ui.dp(32),ui.dp(32)));
   TextView l=ui.label(e.label,19,ui.text,false);l.setSingleLine(true);l.setEllipsize(android.text.TextUtils.TruncateAt.END);l.setPaddingRelative(ui.dp(16),0,ui.dp(8),0);r.addView(l,new LinearLayout.LayoutParams(0,-2,1));
   if(e.more){ImageView m=new ImageView(ui.activity);m.setImageDrawable(HuControls.icon(ui.activity,"encore_icon_chevron_right_24",ui.secondary));if(ui.rhd)m.setScaleX(-1);r.addView(m,new LinearLayout.LayoutParams(ui.dp(24),ui.dp(24)));}
   r.setContentDescription(e.label);r.setOnClickListener(v->e.run.run());if(e.applies!=null)follow(ui,r,e.applies);rows.addView(r);
  }
 }
 /** Greys a row out, in place, while its entry does not apply. */
 private static void follow(HuUi ui,View row,java.util.function.BooleanSupplier applies){
  HuSession session=HuSession.get(ui.activity);
  HuSession.Listener listener=s->{boolean on=applies.getAsBoolean();row.setEnabled(on);row.setAlpha(on?1f:.4f);};
  row.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
   public void onViewAttachedToWindow(View v){session.add(listener);}
   public void onViewDetachedFromWindow(View v){session.remove(listener);}
  });
 }
 static String text(String key){
  String lang=Locale.getDefault().getLanguage();int row=lang.equals("uk")?1:lang.equals("ru")?2:lang.equals("ar")?3:lang.equals("zh")?4:0;
  String[][] t={
   {"Go to artist","Go to album","Choose an artist","More options"},
   {"Перейти до виконавця","Перейти до альбому","Оберіть виконавця","Більше опцій"},
   {"Перейти к исполнителю","Перейти к альбому","Выберите исполнителя","Другие действия"},
   {"الانتقال إلى الفنان","الانتقال إلى الألبوم","اختر فنانًا","خيارات أخرى"},
   {"前往艺人","前往专辑","选择艺人","更多选项"}
  };
  return t[row][key.equals("go_artist")?0:key.equals("go_album")?1:key.equals("choose_artist")?2:3];
 }
}
