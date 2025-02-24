package GUI

import app.dropShadow
import scalafx.scene.layout.VBox
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.Includes.*


class StatsContent extends VBox:
  alignment = Pos.Center
  spacing = 20
  style = "-fx-background-color: #23405C;"
  effect = dropShadow
  children = Seq(
    new Text("📊 Stats Page"):
      style = "-fx-font-size: 24px; -fx-fill: white;"
  )
