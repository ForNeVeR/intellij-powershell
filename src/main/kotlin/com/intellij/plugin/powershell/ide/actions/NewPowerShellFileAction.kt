/*
 * SPDX-FileCopyrightText: 2017-2020 Andrey Dernov <https://github.com/ant-druha/>
 * SPDX-FileCopyrightText: 2026 intellij-powershell contributors <https://github.com/intellij-powershell/intellij-powershell>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.intellij.plugin.powershell.ide.actions

import com.intellij.ide.actions.CreateFileFromTemplateAction
import com.intellij.ide.actions.CreateFileFromTemplateDialog
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.plugin.powershell.PowerShellIcons
import com.intellij.plugin.powershell.ide.MessagesBundle
import com.intellij.psi.PsiDirectory

class NewPowerShellFileAction : CreateFileFromTemplateAction(), DumbAware {
  override fun getActionName(directory: PsiDirectory?, newName: String, templateName: String?): String =
    MessagesBundle.message("new.file.command.name", newName)

  override fun buildDialog(project: Project, directory: PsiDirectory, builder: CreateFileFromTemplateDialog.Builder) {
    builder
      .setTitle(MessagesBundle.message("new.file.dialog.title"))
      .addKind(MessagesBundle.message("new.file.kind.script"), PowerShellIcons.FILE, "PowerShell Script.ps1")
      .addKind(MessagesBundle.message("new.file.kind.module"), PowerShellIcons.FILE, "PowerShell Module.psm1")
  }
}
