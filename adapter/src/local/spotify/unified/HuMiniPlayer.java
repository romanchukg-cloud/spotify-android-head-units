package local.spotify.unified;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
/**
 * Our mini-player: a rounded card with the controls first (with shuffle and repeat around them
 * and the devices at the end where the card is wide, as in the player), then like, cover and
 * title (the New style order) and the time (elapsed / length, where the card is wide enough; the device that
 * plays, in place of the artist, when it is not this car), on the blurred
 * cover (with "Colour from cover art"; plain otherwise; a new track's cover and blur fade in over the old ones) and a thin progress line. Tapping the cover or the title, or a swipe up, opens the player; a swipe to the
 * left or right switches to the next or previous track (HuSkipSwipe). The controls and
 * the progress line stay left-to-right in right-to-left languages, as media controls do in
 * Material. In a pane narrower than a full screen (under 900 dp: a split screen, portrait or not) the
 * card keeps one row, in the same order, but drops shuffle, repeat, the time and the devices: the
 * three controls, as large as the width allows, and like, cover, title (it scrolls when it does not
 * fit) and artist, and the track menu once the pane is 600 dp wide. The controls are on the driver's
 * side in every layout: on the left, or on the right with right-hand drive.
 */
final class HuMiniPlayer extends LinearLayout implements HuSession.Listener {
 private final HuUi ui;private final HuSession session;private final ImageView play,like,shuffle,repeat,devices,more,prev,next;private final LinearLayout controls,texts,zone;private final HuUi.Cover cover;private final TextView title,artist,time;private boolean roomy=true,full=true,compact,tight,menu,arranged;private String away;
 private final Paint progress=new Paint(Paint.ANTI_ALIAS_FLAG),track=new Paint(Paint.ANTI_ALIAS_FLAG);private final boolean accent;private float fraction;private String art;private int tint;
 private final Runnable tick=new Runnable(){public void run(){update();if(isAttachedToWindow() && session.playing())postDelayed(this,1000);}};
 HuMiniPlayer(HuUi ui,boolean accent,Runnable expand){
  super(ui.activity);this.ui=ui;this.accent=accent;session=HuSession.get(ui.activity);setWillNotDraw(false);
  setGravity(Gravity.CENTER_VERTICAL);
  tint=ui.card;GradientDrawable bg=HuUi.round(tint,ui.dp(22));setBackground(bg);setClipToOutline(true);setOutlineProvider(ViewOutlineProvider.BACKGROUND);
  // Playback controls keep their left-to-right order in right-to-left languages (Material).
  // The cover and texts of the narrow card slide inside this clipped zone while a swipe skips a track, so they never cross the buttons.
  zone=new LinearLayout(ui.activity);zone.setGravity(Gravity.CENTER_VERTICAL);
  controls=new LinearLayout(ui.activity);controls.setGravity(Gravity.CENTER_VERTICAL);controls.setLayoutDirection(LAYOUT_DIRECTION_LTR);
  shuffle=HuControls.button(ui,"encore_icon_shuffle_24",HuText.get("shuffle"),ui.dp(64),v->session.send(session.shuffle()));
  prev=HuControls.button(ui,"encore_icon_skip_back_24",HuText.get("previous"),ui.dp(64),v->session.previous());
  play=HuControls.play(ui,ui.dp(64),v->session.playPause());
  next=HuControls.button(ui,"encore_icon_skip_forward_24",HuText.get("next"),ui.dp(64),v->session.next());
  repeat=HuControls.button(ui,"encore_icon_repeat_24",HuText.get("repeat"),ui.dp(64),v->session.cycleRepeat());
  like=HuControls.button(ui,"encore_icon_heart_24","",ui.dp(64),v->session.send(session.like()));
  more=HuControls.button(ui,"encore_icon_more_alt_24",HuMenu.text("more"),ui.dp(64),v->HuMenu.show(ui,HuMenu.Track.playing(session)));
  cover=new HuUi.Cover(ui,ui.dp(8));
  texts=new LinearLayout(ui.activity);texts.setOrientation(VERTICAL);
  title=HuControls.title(ui,21,1);
  // A long title scrolls instead of being cut off, since the narrow card leaves it little room.
  HuControls.marquee(ui,title);
  artist=ui.label("",17,ui.secondary,false);artist.setSingleLine(true);artist.setEllipsize(android.text.TextUtils.TruncateAt.END);
  texts.addView(title);texts.addView(artist);
  // Tabular digits, so the time does not shift as it counts; always left-to-right.
  time=ui.label("",17,ui.secondary,false);time.setFontFeatureSettings("tnum");time.setTextDirection(TEXT_DIRECTION_LTR);time.setVisibility(GONE);
  devices=HuControls.button(ui,"encore_icon_connect_to_devices_24",HuText.get("devices"),ui.dp(64),v->HuConnect.menu(ui));
  cover.setOnClickListener(v->expand.run());texts.setOnClickListener(v->expand.run());this.expand=expand;slop=android.view.ViewConfiguration.get(ui.activity).getScaledTouchSlop();
  skip=new HuSkipSwipe(ui,session,cover,texts);
  progress.setColor(ui.text);track.setColor(ui.text);track.setAlpha(46);
  // Right-hand drive mirrors the card: the controls on the right, the title next to the cover. The
  // driver's side alone decides, so a right-to-left language does not move the controls away from the driver.
  setLayoutDirection(ui.rhd?LAYOUT_DIRECTION_RTL:LAYOUT_DIRECTION_LTR);
  connect=s->{String a=HuConnect.elsewhere(s)?String.format(HuText.get("playing_on"),HuConnect.name(HuConnect.active(s))):null;if(java.util.Objects.equals(a,away))return;away=a;changed(session);};
 }

 /** Fits a button to a size (dp) with the icon filling its share of it (percent padding). */
 private void fit(ImageView b,int dp,int padPercent,int startMarginDp){
  int size=ui.dp(dp),pad=size*padPercent/100;LayoutParams p=new LayoutParams(size,size);p.setMarginStart(ui.dp(startMarginDp));
  b.setLayoutParams(p);b.setPadding(pad,pad,pad,pad);
 }
 private void clear(){zone.removeAllViews();removeAllViews();controls.removeAllViews();}
 /** The single row of a wide card: controls, like, cover, title, time, devices. */
 private void arrangeRow(){
  clear();setOrientation(HORIZONTAL);setMinimumHeight(ui.dp(104));setPaddingRelative(ui.dp(12),ui.dp(10),ui.dp(20),ui.dp(10));
  fit(shuffle,64,30,0);fit(prev,64,30,0);fit(play,64,28,8);fit(next,64,30,8);fit(repeat,64,30,0);fit(like,64,30,12);fit(devices,64,30,8);fit(more,48,28,8);
  controls.addView(shuffle);controls.addView(prev);controls.addView(play);controls.addView(next);controls.addView(repeat);
  addView(controls);addView(like);
  LayoutParams c=new LayoutParams(ui.dp(76),ui.dp(76));c.setMarginStart(ui.dp(24));addView(cover,c);
  texts.setPaddingRelative(ui.dp(16),0,0,0);title.setTextSize(21);artist.setTextSize(17);addView(texts,new LayoutParams(0,-2,1));
  LayoutParams tp=new LayoutParams(-2,-2);tp.setMarginStart(ui.dp(16));addView(time,tp);addView(devices);addView(more);
 }
 /**
  * The one row of a narrow card, in the order of the wide one: previous, play and next, like, cover, title and artist, and the menu where there is room.
  * A tight card (a pane at full interface scale) takes smaller buttons rather than lose one.
  */
 private void arrangeCompact(){
  clear();setOrientation(HORIZONTAL);setMinimumHeight(0);setPaddingRelative(ui.dp(6),ui.dp(10),ui.dp(12),ui.dp(16));
  int skipSize=tight?44:52,playSize=tight?52:60,likeSize=tight?40:44,art=tight?44:48;
  // The menu's icon fills its frame and the like's does not, so it gets more padding to look the same size.
  fit(prev,skipSize,30,0);fit(play,playSize,28,0);fit(next,skipSize,30,0);fit(like,likeSize,12,0);fit(more,likeSize,21,0);
  zone.addView(cover,new LayoutParams(ui.dp(art),ui.dp(art)));
  texts.setPaddingRelative(ui.dp(10),0,ui.dp(4),0);title.setTextSize(18);artist.setTextSize(14);zone.addView(texts,new LayoutParams(0,-2,1));
  controls.addView(prev);controls.addView(play);controls.addView(next);
  addView(controls,new LayoutParams(-2,-2));addView(like);
  LayoutParams z=new LayoutParams(0,-2,1);z.setMarginStart(ui.dp(8));addView(zone,z);if(menu)addView(more);
 }
 /** Rearranges the card for its width. */
 private void arrange(){if(compact)arrangeCompact();else arrangeRow();post(()->changed(session));}
 /** Chooses the wide or the narrow row before the card is measured, so a narrow pane never shows the wide one. */
 protected void onMeasure(int w,int h){
  int width=MeasureSpec.getSize(w);boolean narrow=width<ui.dp(900),snug=width<ui.dp(420),room=width>=ui.dp(600);
  if(!arranged || narrow!=compact || snug!=tight || room!=menu){arranged=true;compact=narrow;tight=snug;menu=room;arrange();}
  super.onMeasure(w,h);
 }
 // A swipe up anywhere on the card opens the player, as a tap on the cover or title does.
 private final Runnable expand;private final int slop;private float downX,downY;private final HuSkipSwipe skip;
 public boolean onInterceptTouchEvent(MotionEvent e){
  if(skip.touch(e))return true;
  if(e.getActionMasked()==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();return false;}
  if(e.getActionMasked()==MotionEvent.ACTION_MOVE){float dx=e.getRawX()-downX,dy=downY-e.getRawY();if(dy>slop*2 && dy>Math.abs(dx)*1.5f){expand.run();return true;}}
  return false;
 }
 public boolean onTouchEvent(MotionEvent e){
  if(skip.touch(e))return true;
  if(e.getActionMasked()==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();return true;}
  if(e.getActionMasked()==MotionEvent.ACTION_MOVE){float dx=e.getRawX()-downX,dy=downY-e.getRawY();if(dy>slop*2 && dy>Math.abs(dx)*1.5f){expand.run();return true;}}
  return super.onTouchEvent(e);
 }
 protected void onAttachedToWindow(){super.onAttachedToWindow();session.add(this);HuConnect.add(getContext(),connect);}
 protected void onDetachedFromWindow(){session.remove(this);HuConnect.remove(connect);removeCallbacks(tick);super.onDetachedFromWindow();}
 private final HuConnect.Listener connect;
 public void changed(HuSession s){
  // A playback error (Premium required, no connection) shows in place of the artist.
  String t=s.title(),error=s.playbackError();HuControls.text(title,t==null?HuText.get("nothing_playing"):t);HuControls.scroll(title,s.playing());
  // Another device plays (Spotify Connect): its name in green in place of the artist.
  artist.setText(error!=null?error:away!=null?away:s.artist()==null?"":s.artist());artist.setTextColor(error!=null?0xffe22134:away!=null?ui.accent:ui.secondary);
  HuControls.playing(ui,play,s.playing());HuControls.custom(ui,like,s.like(),s.liked());
  if(full){
   HuControls.custom(ui,shuffle,s.shuffle(),s.shuffled());
   int mode=s.repeat();repeat.setImageDrawable(HuControls.icon(getContext(),mode==HuSession.REPEAT_ONE?"encore_icon_repeat_once_24":"encore_icon_repeat_24",mode==HuSession.REPEAT_NONE?ui.text:ui.accent));
   repeat.setVisibility(VISIBLE);
  }else{shuffle.setVisibility(GONE);repeat.setVisibility(GONE);}
  devices.setVisibility(full && !compact?VISIBLE:GONE);
  devices.setImageDrawable(HuControls.icon(getContext(),"encore_icon_connect_to_devices_24",away!=null?ui.accent:ui.text));
  String a=s.art();if(a==null?art!=null:!a.equals(art)){art=a;HuCovers.load(getContext(),a,ui.dp(76),(b,color)->{if(java.util.Objects.equals(a,art)){cover.show(b);if(accent && b!=null)HuMotion.background(this,new HuUi.Blur(ui,b,ui.dp(22),ui.dark?0xb3000000:0xb3ffffff));else{if(!(getBackground() instanceof GradientDrawable)){tint=0;setBackground(HuUi.round(ui.card,ui.dp(22)));}tint(color);}}});}
  update();removeCallbacks(tick);if(s.playing())postDelayed(tick,1000);
 }
 private void tint(Integer color){
  if(!accent)color=null;
  int t=color==null?ui.card:CoverAccent.tone(color,ui.dark,0.42f);if(t==tint)return;tint=t;
  ((GradientDrawable)getBackground()).setColor(t);
 }
 private void update(){
  long d=session.duration(),p=session.position();fraction=d>0?Math.min(1f,p/(float)d):0f;
  boolean shown=d>0 && roomy && !compact;time.setVisibility(shown?VISIBLE:GONE);if(shown)time.setText(HuControls.time(Math.min(p,d))+" / "+HuControls.time(d));
  invalidate();
 }
 /**
  * The time needs a wide card (a full screen or half of one), shuffle, repeat and the devices a
  * wider one (about a full screen); narrower, the title keeps the room.
  */
 protected void onSizeChanged(int w,int h,int ow,int oh){
  super.onSizeChanged(w,h,ow,oh);boolean r=w>=ui.dp(640),f=w>=ui.dp(900);
  if(r!=roomy || f!=full){roomy=r;full=f;post(()->changed(session));}
 }
 /** The progress: a thin rounded bar inside the card, clear of its rounded corners, over a faint track. */
 protected void dispatchDraw(Canvas c){
  super.dispatchDraw(c);float h=ui.dp(3),inset=ui.dp(22),bottom=getHeight()-ui.dp(6),width=getWidth()-2*inset;if(width<=0)return;
  c.drawRoundRect(inset,bottom-h,inset+width,bottom,h/2,h/2,track);
  if(fraction>0)c.drawRoundRect(inset,bottom-h,inset+Math.max(h,width*fraction),bottom,h/2,h/2,progress);
 }
}
