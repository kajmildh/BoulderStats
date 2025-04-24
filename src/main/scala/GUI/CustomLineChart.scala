package GUI

import java.time.LocalDate
import scalafx.scene.layout.Pane
import scalafx.scene.shape.{Line, Polyline, Circle}
import scalafx.scene.text.Text
import scalafx.scene.paint.Color
import scalafx.scene.transform.Rotate
import model.FontGrade

class CustomLineChart extends Pane {
  private val leftMargin = 70.0
  private val rightMargin = 10.0
  private val topMargin = 10.0
  private val bottomMargin = 50.0

  def setData(data: Seq[(LocalDate, Double)], xLabel: String, yLabel: String): Unit =
    children.clear()

    val chartWidth = width.value - 70
    val chartHeight = height.value

    if (data.isEmpty) then
      children.add(new Text("No data available") {
        translateX = chartWidth / 2
        translateY = chartHeight / 2
        fill = Color.White
      })
      return

    val plotWidth = chartWidth - leftMargin - rightMargin
    val plotHeight = chartHeight - topMargin - bottomMargin

    val dates = data.map(_._1.toEpochDay)
    val minDate = dates.min
    val maxDate = dates.max
    val dateRange = if (maxDate == minDate) 1 else maxDate - minDate

    val values = data.map(_._2)
    val minValue = values.min
    val maxValue = values.max
    val valueRange = if (maxValue == minValue) 1 else maxValue - minValue

    val xAxis = new Line {
      startX = leftMargin
      startY = chartHeight - bottomMargin
      endX = chartWidth - rightMargin
      endY = chartHeight - bottomMargin
      stroke = Color.White
    }

    val yAxis = new Line {
      startX = leftMargin
      startY = topMargin
      endX = leftMargin
      endY = chartHeight - bottomMargin
      stroke = Color.White
    }
    children.addAll(xAxis, yAxis)

    val xTicks = (0 to 4).map { i =>
      val dateEpoch = minDate + (i * dateRange / 4.0)
      val date = LocalDate.ofEpochDay(dateEpoch.toLong)
      val x = leftMargin + (i * plotWidth / 4.0)
      val tick = new Line {
        startX = x
        startY = chartHeight - bottomMargin
        endX = x
        endY = chartHeight - bottomMargin + 5
        stroke = Color.White
      }
      val label = new Text(x - 20, chartHeight - bottomMargin + 20, date.toString) { fill = Color.White }
      (tick, label)
    }
    xTicks.foreach { case (t, l) =>
      children.add(t)
      children.add(l)
    }

     val yTicks = (0 to 4).map { i =>
        val value =
          if (yLabel.contains("Grade")) then
            FontGrade.reverseMapping(3.0 + i * 3)
          else
            minValue + (i * valueRange / 4.0)
        val y = chartHeight - bottomMargin - (i * plotHeight / 4.0)
        val tick = new Line {
          startX = leftMargin - 5
          startY = y
          endX = leftMargin
          endY = y
          stroke = Color.White
        }
        val label =
          value match
            case e: String => new Text(leftMargin - 40, y + 5, s"${value}") { fill = Color.White }
            case e: Double => new Text(leftMargin - 40, y + 5, f"$e%.1f") { fill = Color.White }
        (tick, label)
      }
      yTicks.foreach { case (t, l) =>
        children.add(t)
        children.add(l)
      }

    val points =
      if (yLabel.contains("Grade")) then
        data.map { case (date, value) =>
          val x = leftMargin + ((date.toEpochDay - minDate).toDouble / dateRange) * plotWidth
          val y = chartHeight - bottomMargin - ((value - 3.0) / 12.0) * plotHeight
          new Circle {
            centerX = x
            centerY = y
            radius = 4
            style = "-fx-border-width: 2; -fx-border-color: #000000; -fx-fill: #EF6510"
          }
        }
      else
        data.map { case (date, value) =>
          val x = leftMargin + ((date.toEpochDay - minDate).toDouble / dateRange) * plotWidth
          val y = chartHeight - bottomMargin - ((value - minValue) / valueRange) * plotHeight
          new Circle {
            centerX = x
            centerY = y
            radius = 4
            style = "-fx-border-width: 2; -fx-border-color: #000000; -fx-fill: #EF6510"
          }
        }
    points.foreach( a => children.add(a) )

    val linePoints =
      if (yLabel.contains("Grade")) then
        data.flatMap { case (date, value) =>
          val x = leftMargin + ((date.toEpochDay - minDate).toDouble / dateRange) * plotWidth
          val y = chartHeight - bottomMargin - ((value - 3.0) / 12.0) * plotHeight
          Seq(x, y)
        }
      else
        data.flatMap { case (date, value) =>
          val x = leftMargin + ((date.toEpochDay - minDate).toDouble / dateRange) * plotWidth
          val y = chartHeight - bottomMargin - ((value - minValue) / valueRange) * plotHeight
          Seq(x, y)
        }

    val polyline = new Polyline {
      style = "-fx-stroke: #EF6510; -fx-stroke-width: 2"
    }
    polyline.points.setAll(linePoints.map(new java.lang.Double(_)): _*)
    children.add(polyline)

    val xLabelText = new Text(chartWidth / 2, chartHeight, xLabel) { fill = Color.White }
    val yLabelText = new Text(10, chartHeight / 2, yLabel) { fill = Color.White }

    //Placing y-axis with rotation and pivot point
    val bounds = yLabelText.layoutBounds.value
    val textWidth  = bounds.getWidth
    val textHeight = bounds.getHeight

    val targetCenterX = (leftMargin - 60) - textWidth/2
    val targetCenterY = topMargin + plotHeight/2 + textHeight/2

    yLabelText.x = targetCenterX
    yLabelText.y = targetCenterY
    yLabelText.fill = Color.White

    yLabelText.transforms.add(new Rotate(-90, targetCenterX + textWidth/2, targetCenterY - textHeight/2))
    children.addAll(xLabelText, yLabelText)
  end setData
}
