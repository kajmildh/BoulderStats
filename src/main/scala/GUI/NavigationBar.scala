package GUI

import app.Scenes
import scalafx.scene.layout.HBox
import scalafx.scene.control.Button
import scalafx.geometry.Pos
import scalafx.beans.property.ObjectProperty
import scalafx.Includes._

object NavigationBar:
  private val baseStyle =
    "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 26px;"

  private val selectedStyle =
    " -fx-border-color: #10EF35; -fx-border-width: 0 0 2 0;"

  def apply(selectedScene: ObjectProperty[Scenes]): HBox =
    val homeButton = new Button("🏠"):
      focusTraversable = false
      style = if selectedScene.value == Scenes.Home then baseStyle + selectedStyle else baseStyle
      onAction = () => selectedScene.value = Scenes.Home

    val calendarButton = new Button("📅"):
      focusTraversable = false
      style = if selectedScene.value == Scenes.Calendar then baseStyle + selectedStyle else baseStyle
      onAction = () => selectedScene.value = Scenes.Calendar

    val statsButton = new Button("📊"):
      focusTraversable = false
      style = if selectedScene.value == Scenes.Stats then baseStyle + selectedStyle else baseStyle
      onAction = () => selectedScene.value = Scenes.Stats

    selectedScene.onChange { (_, _, newValue) =>
      homeButton.style = if newValue == Scenes.Home then baseStyle + selectedStyle else baseStyle
      calendarButton.style = if newValue == Scenes.Calendar then baseStyle + selectedStyle else baseStyle
      statsButton.style = if newValue == Scenes.Stats then baseStyle + selectedStyle else baseStyle
    }

    new HBox:
      spacing = 30
      alignment = Pos.Center
      style = "-fx-background-color: #1A1A1A; -fx-padding: 10px;"
      children = Seq(calendarButton, homeButton, statsButton)
