/*
 *  MIT License
 *
 *  Copyright (c) 2020-2026 MASES s.r.l.
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 */

package generics;

import java.util.Iterator;

import org.mases.jcobridge.netreflection.JCOReflector;
import system.Console;
import system.Environment;
import system.collections.generic.HashSet_1;
import system.collections.generic.List_1;

/**
 * Checks the contract of the java.util.Iterator returned by the enumerable .NET objects.
 * <p>
 * In .NET MoveNext() both advances the enumerator and tells whether there is another element; in Java
 * hasNext() must not move the iterator, and next() must work even if hasNext() has not been called.
 * A for-each calls hasNext() once for each next(), so it works also with an adapter that maps hasNext()
 * to MoveNext(); callers that ask twice (for example the Clojure sequences) lose elements.
 */
public class GenericIteratorContract {

    private static void assertEquals(String what, int expected, int actual) {
        if (expected != actual) {
            throw new AssertionError(what + ": expected " + expected + ", was " + actual);
        }
    }

    private static void assertFalse(String what, boolean actual) {
        if (actual) {
            throw new AssertionError(what + ": expected false, was true");
        }
    }

    private static Iterator<?> iteratorOf(Object enumerable) {
        return ((Iterable<?>) enumerable).iterator();
    }

    /** The number of the elements left in the iterator, with one hasNext() for each next(). */
    private static int drain(Iterator<?> it) {
        int n = 0;
        while (it.hasNext()) {
            it.next();
            n++;
        }
        return n;
    }

    private static List_1<system.Object> newList(int count) throws Throwable {
        List_1<system.Object> list = new List_1<system.Object>() {
        };
        for (int i = 0; i < count; i++) {
            list.Add(new system.Object());
        }
        return list;
    }

    private static HashSet_1<system.Object> newHashSet(int count) throws Throwable {
        HashSet_1<system.Object> set = new HashSet_1<system.Object>() {
        };
        for (int i = 0; i < count; i++) {
            set.Add(new system.Object());
        }
        return set;
    }

    /** The loop of a for-each: one hasNext() for each next(). */
    static void testOneHasNextForEachNext() throws Throwable {
        assertEquals("elements of a list", 3, drain(iteratorOf(newList(3))));
        assertEquals("elements of a hash set", 3, drain(iteratorOf(newHashSet(3))));
    }

    /** hasNext() does not move the iterator: asking twice leaves all the elements. */
    static void testHasNextDoesNotMoveTheIterator() throws Throwable {
        Iterator<?> it = iteratorOf(newList(3));
        it.hasNext();
        it.hasNext();
        assertEquals("elements of a list after two hasNext", 3, drain(it));

        Iterator<?> setIt = iteratorOf(newHashSet(3));
        setIt.hasNext();
        setIt.hasNext();
        assertEquals("elements of a hash set after two hasNext", 3, drain(setIt));
    }

    /** What the Clojure sequences do: a hasNext() as a check for emptiness, then the usual loop. */
    static void testEmptinessCheckBeforeTheLoop() throws Throwable {
        Iterator<?> it = iteratorOf(newList(3));
        if (!it.hasNext()) {
            throw new AssertionError("The list is not empty");
        }
        assertEquals("elements after the emptiness check", 3, drain(it));
    }

    /** next() must work also without a hasNext() before it. */
    static void testNextWithoutHasNext() throws Throwable {
        Iterator<?> it = iteratorOf(newList(3));
        for (int i = 0; i < 3; i++) {
            it.next();
        }
        assertFalse("hasNext after the last next", it.hasNext());
    }

    /** The end is stable: hasNext() keeps answering false, and an empty collection has no elements. */
    static void testEndOfTheIteration() throws Throwable {
        Iterator<?> it = iteratorOf(newList(1));
        assertEquals("elements of a list with one element", 1, drain(it));
        assertFalse("first hasNext at the end", it.hasNext());
        assertFalse("second hasNext at the end", it.hasNext());

        Iterator<?> empty = iteratorOf(newList(0));
        assertFalse("hasNext of an empty list", empty.hasNext());
        assertFalse("second hasNext of an empty list", empty.hasNext());
    }

    public static void main(String[] args) {
        try {
            JCOReflector.init(args);

            testOneHasNextForEachNext();
            testHasNextDoesNotMoveTheIterator();
            testEmptinessCheckBeforeTheLoop();
            testNextWithoutHasNext();
            testEndOfTheIteration();

            Console.WriteLine("Exiting with success");
            Environment.Exit(0);
        } catch (Throwable tre) {
            tre.printStackTrace();
            System.exit(-1);
        }
    }
}
