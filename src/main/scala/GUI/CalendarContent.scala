package GUI

import app.dropShadow
import scalafx.scene.layout.VBox
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.Includes.*


class CalendarContent extends VBox:
  alignment = Pos.Center
  spacing = 20
  style = "-fx-background-color: linear-gradient(to bottom, #3D1F7A, #22224F); -fx-padding: 20px;"
  effect = dropShadow
  children = Seq(
    new Text("📅 Calendar Page"):
      style = "-fx-font-size: 24px; -fx-fill: white;"
  )
