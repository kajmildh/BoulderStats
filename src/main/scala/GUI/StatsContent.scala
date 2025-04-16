package GUI

import app.dropShadow
import scalafx.scene.layout.{HBox, Priority, VBox}
import scalafx.scene.control.{Button, ComboBox, TextField}
import scalafx.scene.text.Text
import scalafx.geometry.{Insets, Pos}
import scalafx.Includes.*

class StatsContent extends HBox {
  style = "-fx-background-color: transparent; -fx-padding: 20px;"
  spacing = 20

  // Left side: Filters, stat selection, and numerical result
  val leftPane = new VBox {
    spacing = 10
    alignment = Pos.TopLeft
    style = "-fx-background-color: linear-gradient(to bottom, #172331, #1A1E23); -fx-padding: 20px; -fx-background-radius: 10;"
    effect = dropShadow
    prefWidth = 300 // Fixed width to balance with right pane

    children = Seq(
      new Text("Statistics") {
        style = "-fx-font-size: 24px; -fx-fill: white; -fx-font-weight: bold;"
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Date Range") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          },
          new TextField {
            promptText = "Start Date (YYYY-MM-DD)"
            style = "-fx-background-color: white; -fx-text-fill: black;"
          },
          new TextField {
            promptText = "End Date (YYYY-MM-DD)"
            style = "-fx-background-color: white; -fx-text-fill: black;"
          }
        )
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Select Statistic") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          },
          new ComboBox[String](Seq("Placeholder Stat 1", "Placeholder Stat 2")) {
            promptText = "Choose a statistic"
            style = "-fx-background-color: white;"
            value = "Placeholder Stat 1"
          },
          new Button("Calculate") {
            style = "-fx-background-color: #BE3DFF; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10;"
            onAction = () => {} // Placeholder
          }
        )
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Result") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          },
          new Text("0") {
            style = "-fx-font-size: 20px; -fx-fill: #39FF14;"
          }
        )
      }
    )
  }

  // Right side: Placeholder for custom line chart
  val rightPane = new VBox {
    alignment = Pos.Center
    style = "-fx-background-color: linear-gradient(to bottom, #172331, #1A1E23); -fx-padding: 20px; -fx-background-radius: 10;"
    effect = dropShadow
    prefWidth = 400 // Wider to accommodate chart
    children = Seq(
      new Text("Line Chart (Time vs Statistic)") {
        style = "-fx-font-size: 20px; -fx-fill: white;"
      },
      new VBox {
        style = "-fx-background-color: #3A3A3A; -fx-pref-width: 350; -fx-pref-height: 300;"
        alignment = Pos.Center
        children = new Text("Custom Chart Placeholder") {
          style = "-fx-font-size: 16px; -fx-fill: white;"
        }
      }
    )
  }

  children = Seq(leftPane, rightPane)
  HBox.setHgrow(rightPane, Priority.Always) // Allow right pane to expand
}