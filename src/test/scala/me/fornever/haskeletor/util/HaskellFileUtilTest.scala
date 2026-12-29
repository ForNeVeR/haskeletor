/*
 * SPDX-FileCopyrightText: 2026 haskeletor contributors <https://github.com/ForNeVeR/haskeletor>
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package me.fornever.haskeletor.util

import com.intellij.openapi.application.WriteAction
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.testFramework.TestApplicationManager
import com.intellij.testFramework.rules.TempDirectory
import org.junit.Assert.assertEquals
import org.junit.{Rule, Test}

import java.nio.file.Files
import scala.annotation.meta.getter

class HaskellFileUtilTest:

  @(Rule @getter) val tempDir = new TempDirectory()

  @Test def savedEditsAreImmediatelyVisibleOnDisk(): Unit =
    TestApplicationManager.getInstance()
    def source(name: String): String = s"module Grid ($name) where\nallPipeCells = 1\n"

    val file = tempDir.newVirtualFile("Grid.hs", source("pipeCells").getBytes)
    // Resolve the path before editing because toNioPath can itself flush pending writes.
    val path = file.toNioPath

    for name <- Seq("allOipeCells", "allPipeCells") do
      val text = source(name)
      WriteAction.runAndWait(() => FileDocumentManager.getInstance().getDocument(file).setText(text))
      HaskellFileUtil.saveFileAsIsInDispatchThread(file)
      assertEquals(text, Files.readString(path))
