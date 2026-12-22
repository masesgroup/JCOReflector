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

package generics

import org.mases.jcobridge.netreflection.JCOReflector
import system.Console
import system.Environment
import system.collections.generic.HashSet_1
import system.collections.generic.List_1

/**
 * Checks the contract of the java.util.Iterator returned by the enumerable .NET objects.
 *
 * In .NET MoveNext() both advances the enumerator and tells whether there is another element; in Java
 * hasNext() must not move the iterator, and next() must work even if hasNext() has not been called.
 * A for-each calls hasNext() once for each next(), so it works also with an adapter that maps hasNext()
 * to MoveNext(); callers that ask twice (for example the Clojure sequences) lose elements.
 */
object GenericIteratorContract {

    private fun assertEquals(what: String, expected: Int, actual: Int) {
        if (expected != actual) {
            throw AssertionError("$what: expected $expected, was $actual")
        }
    }

    private fun assertFalse(what: String, actual: Boolean) {
        if (actual) {
            throw AssertionError("$what: expected false, was true")
        }
    }

    private fun iteratorOf(enumerable: Any): Iterator<*> = (enumerable as Iterable<*>).iterator()

    /** The number of the elements left in the iterator, with one hasNext() for each next(). */
    private fun drain(iterator: Iterator<*>): Int {
        var n = 0
        while (iterator.hasNext()) {
            iterator.next()
            n++
        }
        return n
    }

    private fun newList(count: Int): List_1<system.Object> {
        val list = object : List_1<system.Object>() {}
        repeat(count) { list.Add(system.Object()) }
        return list
    }

    private fun newHashSet(count: Int): HashSet_1<system.Object> {
        val set = object : HashSet_1<system.Object>() {}
        repeat(count) { set.Add(system.Object()) }
        return set
    }

    /** The loop of a for-each: one hasNext() for each next(). */
    private fun testOneHasNextForEachNext() {
        assertEquals("elements of a list", 3, drain(iteratorOf(newList(3))))
        assertEquals("elements of a hash set", 3, drain(iteratorOf(newHashSet(3))))
    }

    /** hasNext() does not move the iterator: asking twice leaves all the elements. */
    private fun testHasNextDoesNotMoveTheIterator() {
        val iterator = iteratorOf(newList(3))
        iterator.hasNext()
        iterator.hasNext()
        assertEquals("elements of a list after two hasNext", 3, drain(iterator))

        val setIterator = iteratorOf(newHashSet(3))
        setIterator.hasNext()
        setIterator.hasNext()
        assertEquals("elements of a hash set after two hasNext", 3, drain(setIterator))
    }

    /** What the Clojure sequences do: a hasNext() as a check for emptiness, then the usual loop. */
    private fun testEmptinessCheckBeforeTheLoop() {
        val iterator = iteratorOf(newList(3))
        if (!iterator.hasNext()) {
            throw AssertionError("The list is not empty")
        }
        assertEquals("elements after the emptiness check", 3, drain(iterator))
    }

    /** next() must work also without a hasNext() before it. */
    private fun testNextWithoutHasNext() {
        val iterator = iteratorOf(newList(3))
        repeat(3) { iterator.next() }
        assertFalse("hasNext after the last next", iterator.hasNext())
    }

    /** The end is stable: hasNext() keeps answering false, and an empty collection has no elements. */
    private fun testEndOfTheIteration() {
        val iterator = iteratorOf(newList(1))
        assertEquals("elements of a list with one element", 1, drain(iterator))
        assertFalse("first hasNext at the end", iterator.hasNext())
        assertFalse("second hasNext at the end", iterator.hasNext())

        val empty = iteratorOf(newList(0))
        assertFalse("hasNext of an empty list", empty.hasNext())
        assertFalse("second hasNext of an empty list", empty.hasNext())
    }

    @JvmStatic
    fun main(args: Array<String>) {
        try {
            JCOReflector.init(args)

            testOneHasNextForEachNext()
            testHasNextDoesNotMoveTheIterator()
            testEmptinessCheckBeforeTheLoop()
            testNextWithoutHasNext()
            testEndOfTheIteration()

            Console.WriteLine("Exiting with success")
            Environment.Exit(0)
        } catch (tre: Throwable) {
            tre.printStackTrace()
            System.exit(-1)
        }
    }
}
