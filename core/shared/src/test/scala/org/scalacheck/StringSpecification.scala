/*
 * ScalaCheck
 * Copyright (c) 2007-2021 Rickard Nilsson. All rights reserved.
 * http://www.scalacheck.org
 *
 * This software is released under the terms of the Revised BSD License.
 * There is NO WARRANTY. See the file LICENSE for the full text.
 */

package org.scalacheck

import org.scalacheck.util.Buildable

object StringSpecification extends Properties("scala.String") {

  property("mkString") = { // Issue #721
    import ScalaVersionSpecific.CollectionConvertersCompat.*
    // The `Buildable.buildableArrayList` and `Buildable.implicitBuildableSeq` conflict in this scope,
    // so we need to explicitly specify which one to use.
    import Buildable.buildableArrayList

    val listOfGens: List[Gen[Char]] = "".toList.map(Gen.const(_))
    val g1: Gen[String] = Gen.sequence(listOfGens).map(_.asScala.mkString)
    val g2: Gen[String] = Gen.sequence(List(Gen.listOf(' ').map(_.mkString))).map(_.asScala.mkString)
    Prop.forAll(g1, g2) { (_, _) =>
      true
    }
  }
}
