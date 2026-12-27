package local.spotify.unified;
import java.util.function.Consumer;
/**
 * A request whose answer moves the user to another page: only the newest one may do so, and none
 * after cancel(), which every navigation of the user's own calls. Main thread only.
 */
final class HuLatest {
 private int current;
 void cancel(){current++;}
 /** The callback for a new request: it runs done unless a newer request or a cancel came first. */
 <T> Consumer<T> only(Consumer<T> done){int mine=++current;return answer->{if(mine==current)done.accept(answer);};}
}
