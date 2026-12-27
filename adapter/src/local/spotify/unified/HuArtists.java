package local.spotify.unified;
import java.util.*;
/**
 * The names in a track's artist line. The backend joins them with commas ("A, B, C"), and some names
 * hold a comma themselves ("Tyler, The Creator"), so a split line alone does not tell the artists.
 * HuMenu asks Spotify's search which joined parts are an artist's name and puts those back together.
 */
final class HuArtists {
 private static final int LONGEST=3,SEARCHES=5;
 private HuArtists(){}
 static List<String> split(String line){
  List<String> n=new ArrayList<>();if(line!=null)for(String p:line.split(",\\s*"))if(!p.trim().isEmpty())n.add(p.trim());return n;
 }
 /** Neighbouring parts that could be one name, the first ones first; few, as each costs a search. */
 static List<String> candidates(List<String> parts){
  Set<String> c=new LinkedHashSet<>();
  for(int i=0;i<parts.size();i++)for(int n=2;n<=LONGEST && i+n<=parts.size();n++)c.add(String.join(", ",parts.subList(i,i+n)));
  List<String> list=new ArrayList<>(c);return list.size()>SEARCHES?list.subList(0,SEARCHES):list;
 }
 /** The artists: the longest joined parts that are a known name, the other parts as they are. Names are in lower case. */
 static List<String> join(List<String> parts,Set<String> known){
  List<String> out=new ArrayList<>();
  for(int i=0;i<parts.size();){
   int take=1;
   for(int n=Math.min(LONGEST,parts.size()-i);n>1;n--)if(known.contains(key(String.join(", ",parts.subList(i,i+n))))){take=n;break;}
   out.add(String.join(", ",parts.subList(i,i+take)));i+=take;
  }
  return out;
 }
 /**
  * The choices to offer. When the searches did not all answer, a comma may still belong to a name, so
  * the whole line is one more choice, after the parts.
  */
 static List<String> choices(List<String> parts,Set<String> known,boolean answered){
  List<String> out=join(parts,known);if(!answered && out.size()>1)out.add(String.join(", ",parts));return out;
 }
 static String key(String name){return name.trim().toLowerCase(Locale.ROOT);}
}
