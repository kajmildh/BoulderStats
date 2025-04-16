package GUI

import app.dropShadow
import scalafx.scene.layout.{BorderPane, HBox, VBox}
import scalafx.scene.control.Button
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.beans.property.ObjectProperty
import scalafx.Includes.*

enum StatsTab:
  case Stats, Data

class StatsContent extends BorderPane:
  style = "-fx-background-color: linear-gradient(to bottom, #3D1F7A, #22224F); -fx-padding: 20px;"
  effect = dropShadow

  val selectedTab: ObjectProperty[StatsTab] = ObjectProperty(StatsTab.Stats)

  private val baseStyle =
    "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 16px;"
  private val selectedStyle =
    " -fx-border-color: #39FF14; -fx-border-width: 0 0 2 0; -fx-font-weight: bold;"

  // Create two buttons for switching tabs
  val statsTabButton = new Button("Stats"):
    focusTraversable = false
    style = baseStyle + selectedStyle
    onAction = () => selectedTab.value = StatsTab.Stats

  val dataTabButton = new Button("Data"):
    focusTraversable = false
    style = baseStyle
    onAction = () => selectedTab.value = StatsTab.Data

  // Top navigation bar for the sub-tabs
  val topNavigation = new HBox:
    spacing = 20
    alignment = Pos.Center
    style = "-fx-padding: 10px;"
    children = Seq(statsTabButton, dataTabButton)

  // Create content for the Stats tab
  val statsContentPane = new VBox:
    alignment = Pos.Center
    spacing = 20
    style = "-fx-background-color: transparent; -fx-padding: 20px;"
    effect = dropShadow
    children = Seq(
      new Text("Stats Tab Content"):
        style = "-fx-font-size: 24px; -fx-fill: white;"
    )

  // Create content for the Data tab
  val dataContentPane = new DataContent

  // Set initial view
  top = topNavigation
  center = statsContentPane

  // Update the center content and button styles when the selected tab changes
  selectedTab.onChange { (_, _, newTab) =>
    newTab match
      case StatsTab.Stats =>
        center = statsContentPane
        statsTabButton.style = baseStyle + selectedStyle
        dataTabButton.style = baseStyle
      case StatsTab.Data =>
        center = dataContentPane
        dataTabButton.style = baseStyle + selectedStyle
        statsTabButton.style = baseStyle
  }
