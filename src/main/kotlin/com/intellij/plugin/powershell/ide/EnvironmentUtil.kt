/*
 * SPDX-FileCopyrightText: 2026 intellij-powershell contributors <https://github.com/intellij-powershell/intellij-powershell>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.intellij.plugin.powershell.ide

import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.openapi.util.SystemInfo
import com.intellij.openapi.util.io.toNioPathOrNull
import java.nio.file.LinkOption
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory

fun findExecutableInPath(pathOrFileNameOrBaseName: String): Path? {
  // Absolute path: just return if exists.
  val path = pathOrFileNameOrBaseName.toNioPathOrNull() ?: return null
  if (path.isAbsolute) {
    // An App Execution Alias (e.g., pwsh.exe installed from Microsoft Store) is a reparse point that cannot be followed,
    // so it only exists when not following links.
    return if (path.exists() || path.exists(LinkOption.NOFOLLOW_LINKS)) path else null
  }

  // Only a bare file name or base name may be looked up in PATH.
  if (pathOrFileNameOrBaseName.isBlank() || pathOrFileNameOrBaseName.any { it == '/' || it == '\\' }) {
    return null
  }

  // Finds either an exact file name, or (on Windows) a base name with any of the executable extensions.
  @Suppress("UnstableApiUsage")
  PathEnvironmentVariableUtil.findFirst(pathOrFileNameOrBaseName)?.let { return it }

  // PathEnvironmentVariableUtil only accepts regular files, and may fail on App Execution Aliases (%LOCALAPPDATA%\Microsoft\WindowsApps\*.exe).
  if (SystemInfo.isWindows) {
    val pathValue = PathEnvironmentVariableUtil.getPathVariableValue() ?: return null
    return findInWindowsPathWithoutFollowingLinks(pathOrFileNameOrBaseName, pathValue)
  }

  return null
}

internal fun findInWindowsPathWithoutFollowingLinks(fileNameOrBaseName: String, pathEnvVarValue: String): Path? {
  val extensions = PathEnvironmentVariableUtil.getWindowsExecutableFileExtensions()
  val lowerName = fileNameOrBaseName.lowercase()
  val candidateNames =
    if (extensions.any { lowerName.endsWith(it) }) listOf(fileNameOrBaseName)
    else extensions.map { fileNameOrBaseName + it } + fileNameOrBaseName

  for (directory in PathEnvironmentVariableUtil.getPathDirs(pathEnvVarValue)) {
    val directoryPath = directory.toNioPathOrNull()?.takeIf { it.isAbsolute } ?: continue
    for (candidateName in candidateNames) {
      val candidate = candidateName.toNioPathOrNull()?.let(directoryPath::resolve) ?: continue
      if (candidate.exists(LinkOption.NOFOLLOW_LINKS) && !candidate.isDirectory(LinkOption.NOFOLLOW_LINKS)) {
        return candidate
      }
    }
  }

  return null
}
