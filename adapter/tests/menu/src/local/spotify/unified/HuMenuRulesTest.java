package local.spotify.unified;
import java.util.*;
/** Plain-JVM checks of HuMenuRules. */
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
  System.out.println("Menu rule checks passed: "+checks);
 }
}
