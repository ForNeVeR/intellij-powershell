/*
 * SPDX-FileCopyrightText: 2026 intellij-powershell contributors <https://github.com/intellij-powershell/intellij-powershell>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.intellij.plugin.powershell.ide

import com.intellij.plugin.powershell.isOnCiServer
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.nio.file.FileSystemException
import java.nio.file.Files
import kotlin.io.path.createTempDirectory
import kotlin.io.path.writeText
import kotlin.test.assertEquals
import kotlin.test.fail

class EnvironmentUtilTests {

  @Test
  fun testResolveExecutablePathResolvesSymlink() {
    val directory = createTempDirectory("environment-util-test")
    try {
      val target = directory.resolve("target.exe").apply { writeText("") }
      val link = directory.resolve("pwsh.exe")
      try {
        Files.createSymbolicLink(link, target.fileName)
      } catch (e: UnsupportedOperationException) {
        skipOrFail("Symbolic links are not supported", e)
      } catch (e: FileSystemException) {
        skipOrFail("Symbolic links cannot be created in this environment", e)
      }

      assertEquals(target.toRealPath(), resolveExecutablePath(link.toString()))
    } finally {
      Files.walk(directory).sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
    }
  }

  private fun skipOrFail(message: String, cause: Exception) {
    if (isOnCiServer) {
      fail("$message, but symbolic link creation is required on CI.", cause)
    }
    assumeTrue(false, message)
  }
}
