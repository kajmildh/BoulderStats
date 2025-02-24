package GUI

import app.dropShadow
import scalafx.scene.layout.VBox
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.Includes.*


class HomeContent extends VBox:
  alignment = Pos.Center
  spacing = 20
  style = "-fx-background-color: #23405C;"
  effect = dropShadow
  children = Seq(
    new Text("🏠 Home Page"):
      style = "-fx-font-size: 24px; -fx-fill: white;"
  )
