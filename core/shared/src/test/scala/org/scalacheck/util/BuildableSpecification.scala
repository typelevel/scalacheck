/*
 * ScalaCheck
 * Copyright (c) 2007-2021 Rickard Nilsson. All rights reserved.
 * http://www.scalacheck.org
 *
 * This software is released under the terms of the Revised BSD License.
 * There is NO WARRANTY. See the file LICENSE for the full text.
 */

package org.scalacheck
package util

import Buildable.*
import ScalaVersionSpecific.*

import scala.collection.immutable
import scala.collection.mutable

object BuildableSpecification {
  def container[C[_]](implicit
      evb: Buildable[String, C[String]],
      evt: C[String] => IterableCompat[String]
  ) = Gen.containerOf[C, String](Gen.alphaStr)

  def buildable[C[_, _]](implicit
      evb: Buildable[(String, Long), C[String, Long]],
      evt: C[String, Long] => IterableCompat[(String, Long)]
  ) = Gen.buildableOf[C[String, Long], (String, Long)](Gen.zip(Gen.alphaStr, Gen.long))

  // TODO: since it is just a test, there's no need to make these vals implicit - no one outside of this file uses them.
  //       Besides, `Gen` instances are not supposed to be implicit, so this is a bit misleading.
  //       Consider removing the implicit modifier in a future release.
  implicit val listGen: Gen[List[String]] = container[List]

  implicit val streamGen: Gen[Stream[String]] = container[Stream]

  implicit val lazyListGen: Gen[LazyList[String]] = container[LazyList]

  implicit val arrayGen: Gen[Array[String]] = container[Array]

  implicit val mutableSetGen: Gen[mutable.Set[String]] = container[mutable.Set]

  implicit val setGen: Gen[Set[String]] = container[Set]

  implicit val immutableSortedSetGen: Gen[immutable.SortedSet[String]] = container[immutable.SortedSet]

  implicit val vectorGen: Gen[Vector[String]] = container[Vector]

  implicit val treeSetGen: Gen[immutable.TreeSet[String]] = container[immutable.TreeSet]

  implicit val hashSetGen: Gen[immutable.HashSet[String]] = container[immutable.HashSet]

  implicit val indexedSeqGen: Gen[immutable.IndexedSeq[String]] = container[immutable.IndexedSeq]

  implicit val seqGen: Gen[immutable.Seq[String]] = container[immutable.Seq]

  implicit val iterableGen: Gen[immutable.Iterable[String]] = container[immutable.Iterable]

  implicit val trieIteratorGen: Gen[immutable.Queue[String]] = container[immutable.Queue]

  implicit val mapGen: Gen[Map[String, Long]] = buildable[Map]

  Gen.buildableOf[Map[String, Int], (String, Int)](Gen.zip(Gen.alphaStr, Gen.choose(0, 100)))

  // java containers
  {
    import CollectionConvertersCompat.*
    import java.util as ju

    // Implicit collection conversions are deprecated since Scala v2.12.0.
    // However, we still need these two here to check that `container` and `buildable` work with Java collections.
    implicit def asMutableBuffer[A](l: ju.List[A]): mutable.Buffer[A] = l.asScala
    implicit def asMutableMap[K, V](m: ju.Map[K, V]): mutable.Map[K, V] = m.asScala

    locally { container[ju.ArrayList]: Gen[ju.ArrayList[String]] }
    locally { buildable[ju.HashMap]: Gen[ju.HashMap[String, Long]] }
  }
}
