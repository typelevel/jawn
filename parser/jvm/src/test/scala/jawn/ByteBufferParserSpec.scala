/*
 * Copyright (c) 2012 Typelevel
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 * the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
 * IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
 * CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package org.typelevel.jawn
package parser

import java.nio.ByteBuffer
import org.scalacheck.Properties
import scala.util.{Failure, Try}

class ByteBufferParserSpec extends Properties("ByteBufferParserSpec") {

  private def parse(s: String): Try[Unit] =
    Parser.parseFromByteBuffer(ByteBuffer.wrap(s.getBytes("UTF-8")))(Facade.NullFacade)

  property("truncated unicode escape is an IncompleteParseException") = {
    List("\"\\u", "\"\\u0", "\"\\u00", "\"\\u000").forall { s =>
      parse(s) match {
        case Failure(_: IncompleteParseException) => true
        case _ => false
      }
    }
  }

  property("truncated multi-byte UTF-8 sequence in an escaped string is an IncompleteParseException") = {
    val bytes = "\"\\n\u20ac".getBytes("UTF-8").dropRight(1)
    Parser.parseFromByteBuffer(ByteBuffer.wrap(bytes))(Facade.NullFacade) match {
      case Failure(_: IncompleteParseException) => true
      case _ => false
    }
  }

  property("parsing agrees with the byte array parser on truncated input") = {
    List("\"\\u", "\"\\u12", "\"\\n\u00e9", "[\"\\u", "{\"a\":\"\\u00").forall { s =>
      val bytes = s.getBytes("UTF-8")
      val bb = Parser.parseFromByteBuffer(ByteBuffer.wrap(bytes))(Facade.NullFacade)
      val ba = Parser.parseFromByteArray(bytes)(Facade.NullFacade)
      bb.isFailure && ba.isFailure && bb.failed.get.getClass == ba.failed.get.getClass
    }
  }
}
