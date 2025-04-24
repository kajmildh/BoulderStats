package GUI

import controller.ClimbingStats
import model.Route
import scalafx.geometry.Pos
import scalafx.scene.layout.{HBox, VBox}
import scalafx.scene.shape.Rectangle
import scalafx.scene.text.Text

class GradeBarChart extends VBox {
  spacing = 2
  maxWidth = 300

  def setData(routes: Seq[Route]): Unit =
    children.clear()
    val counts = ClimbingStats.getGradeCounts(routes)
    if (counts.forall(_._2 == 0)) then
      children.add(new Text("No climbs recorded") {
        style = "-fx-font-size: 16px; -fx-fill: white;"
      })
    else
      val maxCount = counts.map(_._2).max
      val maxBarWidth = 300.0
      counts.foreach { case (grade, count) =>
        val barWidth = if (maxCount == 0) 0 else (count.toDouble / maxCount) * maxBarWidth
        val hbox = new HBox {
          spacing = 5
          children = Seq(
            new HBox {
              minWidth = 25
              alignment = Pos.CenterLeft
              children = Seq(new Text(grade) { style = "-fx-fill: white;" })
            },
            new Rectangle {
              width = barWidth
              height = 15
              style = "-fx-fill: #EF6510"
            },
            new Text(count.toString) {
              prefWidth = 30
              style = "-fx-fill: white;"
            }
          )
        }
        children.add(hbox)
      }
  end setData
}