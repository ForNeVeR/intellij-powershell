/*
 * SPDX-FileCopyrightText: 2026 intellij-powershell contributors <https://github.com/intellij-powershell/intellij-powershell>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.intellij.plugin.powershell.ide

import com.intellij.openapi.util.SystemInfo
import com.intellij.plugin.powershell.isOnCiServer
import org.junit.jupiter.api.Assumptions.abort
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.nio.file.LinkOption
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.nameWithoutExtension
import kotlin.test.assertEquals
import kotlin.test.fail

class EnvironmentUtilTests {

  @Test
  fun testFindExecutableInPathFindsAppExecutionAlias() {
    assumeTrue(SystemInfo.isWindows, "App Execution Aliases are only available on Windows")
    val alias = findAnyAppExecutionAlias() ?: skipOrFail("No App Execution Aliases found in the current environment")
    val aliasDirectory = alias.parent.toString()

    assertEquals(alias, findExecutableInPath(alias.toString()))
    assertEquals(alias, findInWindowsPathWithoutFollowingLinks(alias.fileName.toString(), aliasDirectory))
    assertEquals(alias, findInWindowsPathWithoutFollowingLinks(alias.nameWithoutExtension, aliasDirectory))
  }

  private fun findAnyAppExecutionAlias(): Path? {
    val localAppData = System.getenv("LOCALAPPDATA") ?: return null
    val aliasDirectory = Path.of(localAppData, "Microsoft", "WindowsApps")
    if (!aliasDirectory.isDirectory()) return null

    // An App Execution Alias is a reparse point that cannot be followed.
    return aliasDirectory.listDirectoryEntries("*.exe").firstOrNull { !it.exists() && it.exists(LinkOption.NOFOLLOW_LINKS) }
  }

  private fun skipOrFail(message: String, cause: Exception? = null): Nothing {
    if (isOnCiServer) {
      fail("$message, but this check is required on CI.", cause)
    }
    abort<Nothing>(message)
  }
}
