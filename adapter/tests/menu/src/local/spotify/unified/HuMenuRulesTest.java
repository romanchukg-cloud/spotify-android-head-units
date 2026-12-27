package local.spotify.unified;
import java.util.*;
/** Plain-JVM checks of HuMenuRules and HuLatest: likes for the shown track only, late lookups dropped, the bar after the buttons. */
public final class HuMenuRulesTest {
 private static int checks;
 private static void same(Object expected,Object actual){checks++;if(!expected.equals(actual))throw new AssertionError("expected "+expected+", got "+actual);}
 public static void main(String[] a){
  String add="ADD_TO_COLLECTION",remove="REMOVE_FROM_COLLECTION";
  same(true,HuMenuRules.likeApplies("track:a",add,"track:a",add));
  // Playback moved on, or the same track was liked elsewhere meanwhile.
  same(false,HuMenuRules.likeApplies("track:a",add,"track:b",add));same(false,HuMenuRules.likeApplies("track:a",add,"track:a",remove));
  same(false,HuMenuRules.likeApplies("track:a",add,"track:a",null));same(false,HuMenuRules.likeApplies(null,add,null,add));
  // A page without a title takes the first real one; an empty answer coming late does not erase it.
  same(true,HuMenuRules.takesTitle("","Album"));same(false,HuMenuRules.takesTitle("",""));same(false,HuMenuRules.takesTitle("",null));
  same(false,HuMenuRules.takesTitle("Album",""));same(false,HuMenuRules.takesTitle("Album","Other"));
  // The bar stays away while any part of the buttons is in view.
  same(false,HuMenuRules.barShows(56));same(false,HuMenuRules.barShows(1));same(false,HuMenuRules.barShows(0));same(true,HuMenuRules.barShows(-1));
  List<String> opened=new ArrayList<>();HuLatest lookup=new HuLatest();
  java.util.function.Consumer<String> only=lookup.only(opened::add);only.accept("answered");same(Arrays.asList("answered"),opened);
  // The user went elsewhere before the answer.
  java.util.function.Consumer<String> late=lookup.only(opened::add);lookup.cancel();late.accept("late");same(1,opened.size());
  // Another artist was chosen before the first answer, which comes last.
  java.util.function.Consumer<String> first=lookup.only(opened::add),second=lookup.only(opened::add);
  second.accept("second");first.accept("first");same(Arrays.asList("answered","second"),opened);
  System.out.println("Menu rule checks passed: "+checks);
 }
}
