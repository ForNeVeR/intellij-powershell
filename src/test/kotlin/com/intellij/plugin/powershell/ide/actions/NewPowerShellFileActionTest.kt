/*
 * SPDX-FileCopyrightText: 2026 intellij-powershell contributors <https://github.com/intellij-powershell/intellij-powershell>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.intellij.plugin.powershell.ide.actions

import com.intellij.ide.fileTemplates.FileTemplateManager
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.plugin.powershell.testFramework.PowerShellTestBase
import com.intellij.testFramework.junit5.TestApplication
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

@TestApplication
class NewPowerShellFileActionTest : PowerShellTestBase() {
  @Test
  fun testActionIsRegistered() {
    val action = ActionManager.getInstance().getAction("NewPowerShellFile")
    assertInstanceOf(NewPowerShellFileAction::class.java, action)
    assertEquals("PowerShell File", action.templatePresentation.text)
  }

  @Test
  fun testTemplatesAreRegistered() {
    val templateManager = FileTemplateManager.getInstance(project)
    assertEquals("ps1", templateManager.getInternalTemplate("PowerShell Script").extension)
    assertEquals("psm1", templateManager.getInternalTemplate("PowerShell Module").extension)
  }
}
