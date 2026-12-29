/**
 * A per-thread note that is emptied and reused for every element. The normal remove() throws the entry away, and the next
 * look creates it again; at thousands of elements per frame that was the largest cost of the whole mod.
 */
final class Slot<T> extends ThreadLocal<T> {
    @Override public void remove(){if(get()!=null)set(null);}
}
