package local.spotify.unified;
import java.util.*;
/** Plain-JVM checks of HuArtists: names with a comma of their own stay one artist. */
public final class HuArtistsTest {
 private static int checks;
 private static void same(Object expected,Object actual){checks++;if(!expected.equals(actual))throw new AssertionError("expected "+expected+", got "+actual);}
 private static List<String> list(String... s){return Arrays.asList(s);}
 private static List<String> artists(String line,String... known){
  Set<String> k=new HashSet<>();for(String s:known)k.add(HuArtists.key(s));return HuArtists.join(HuArtists.split(line),k);
 }
 public static void main(String[] a){
  same(list(),HuArtists.split(null));same(list(),HuArtists.split(" , "));same(list("Wham!"),HuArtists.split("Wham!"));same(list("A","B","C"),HuArtists.split("A, B,C"));
  // A line of one name needs no search; two names need one.
  same(list(),HuArtists.candidates(list("Sia")));same(list("Tyler, The Creator"),HuArtists.candidates(list("Tyler","The Creator")));
  same(list("A, B","A, B, C","B, C"),HuArtists.candidates(list("A","B","C")));
  same(5,HuArtists.candidates(list("A","B","C","D","E","F","G","H")).size());
  same(list("Tyler, The Creator"),artists("Tyler, The Creator","Tyler, The Creator"));
  same(list("Tyler, The Creator","Kali Uchis"),artists("Tyler, The Creator, Kali Uchis","tyler, the creator","Kali Uchis"));
  same(list("Kali Uchis","Tyler, The Creator"),artists("Kali Uchis, Tyler, The Creator","TYLER, THE CREATOR"));
  same(list("Earth, Wind & Fire","The Emotions"),artists("Earth, Wind & Fire, The Emotions","Earth, Wind & Fire"));
  same(list("Crosby, Stills, Nash & Young"),artists("Crosby, Stills, Nash & Young","Crosby, Stills, Nash & Young"));
  // Two artists stay two when the search knows no such joined name.
  same(list("Kygo","The Chainsmokers"),artists("Kygo, The Chainsmokers","Kygo","The Chainsmokers"));
  // Searches that did not answer leave the comma in doubt: the whole name is a choice too, after the parts.
  Set<String> none=new HashSet<>(),tyler=new HashSet<>(Arrays.asList("tyler, the creator"));
  same(list("Tyler","The Creator","Tyler, The Creator"),HuArtists.choices(list("Tyler","The Creator"),none,false));
  same(list("Tyler, The Creator"),HuArtists.choices(list("Tyler","The Creator"),tyler,false));
  same(list("Kygo","The Chainsmokers"),HuArtists.choices(list("Kygo","The Chainsmokers"),none,true));
  System.out.println("Artist line checks passed: "+checks);
 }
}
