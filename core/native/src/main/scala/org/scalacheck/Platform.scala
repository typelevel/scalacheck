/*
 * ScalaCheck
 * Copyright (c) 2007-2021 Rickard Nilsson. All rights reserved.
 * http://www.scalacheck.org
 *
 * This software is released under the terms of the Revised BSD License.
 * There is NO WARRANTY. See the file LICENSE for the full text.
 */

package org.scalacheck

import scala.scalanative.reflect.Reflect
import org.typelevel.scalaccompat.annotation.unused

import Test.*

private[scalacheck] object Platform {

  def runWorkers(
      @unused params: Parameters,
      workerFun: Int => Result,
      @unused stop: () => Unit
  ): Result = {
    workerFun(0)
  }

  def loadModule(name: String, @unused loader: ClassLoader): AnyRef = {
    Reflect
      .lookupLoadableModuleClass(name + "$")
      .getOrElse(throw new ClassNotFoundException(name + "$"))
      .loadModule()
      .asInstanceOf[AnyRef]
  }

  def newInstance(name: String, @unused loader: ClassLoader, paramTypes: Seq[Class[?]])(args: Seq[AnyRef]): AnyRef = {
    Reflect
      .lookupInstantiatableClass(name)
      .getOrElse(throw new ClassNotFoundException(name))
      .getConstructor(paramTypes*)
      .getOrElse(throw new NoSuchMethodError(paramTypes.mkString("<init>(", ",", ")")))
      .newInstance(args*)
      .asInstanceOf[AnyRef]
  }

  type EnableReflectiveInstantiation = scala.scalanative.reflect.annotation.EnableReflectiveInstantiation

  def getClassLoader: ClassLoader = null
}
