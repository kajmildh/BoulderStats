package GUI

import scalafx.scene.layout.{BorderPane, ColumnConstraints, GridPane, HBox, RowConstraints, VBox, StackPane}
import scalafx.scene.control.{Button, Label}
import scalafx.geometry.{HPos, Pos}
import scalafx.scene.paint.Color
import java.time.{DayOfWeek, LocalDate}
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import scalafx.Includes.*
import controller.SessionManager
import scalafx.beans.property.ObjectProperty
import app.dropShadow
import scalafx.scene.shape.Circle
import scala.collection.mutable.ListBuffer

enum CalendarView:
  case Month, Week

class CalendarContent extends BorderPane {
  style = "-fx-background-color: linear-gradient(to bottom, #3D1F7A, #22224F); -fx-padding: 30;"
  effect = dropShadow

  private var currentMonthDate: LocalDate = LocalDate.now.withDayOfMonth(1)
  private var currentWeekDate: LocalDate = LocalDate.now

  private val selectedView = ObjectProperty(CalendarView.Month)

  private val monthGridPane = new GridPane {
    style = "-fx-padding: 15 0 0 0;"
    hgap = 6
    vgap = 6
    alignment = Pos.Center
    columnConstraints ++= Seq.fill(7)(new ColumnConstraints {
    prefWidth = 70
    })
    rowConstraints += new RowConstraints()
    rowConstraints ++= Seq.fill(5)(new RowConstraints {
    prefHeight = 70
    })
  }
  private val weekGridPane = new GridPane {
    style = "-fx-padding: 25 0 0 0;"
    hgap = 5
    vgap = 5
    alignment = Pos.Center
    columnConstraints ++= Seq.fill(7)(new ColumnConstraints {
    prefWidth = 130
    })
    rowConstraints += new RowConstraints()
    rowConstraints += new RowConstraints {
      prefHeight = 125
    }
  }

  private val monthLabel = new Label {
    text = currentMonthDate.getMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + currentMonthDate.getYear
    style = "-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;"
    prefWidth = 140
    alignment = Pos.Center
  }
  private val prevMonthButton = new Button("\uD83E\uDC70") {
    style = "-fx-background-color: #55B7D0; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 10; -fx-font-weight: bold;"
    onAction = () => {
      currentMonthDate = currentMonthDate.minusMonths(1)
      updateMonthGrid()
    }
  }
  private val nextMonthButton = new Button("\uD83E\uDC72") {
    style = "-fx-background-color: #55B7D0; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 10; -fx-font-weight: bold;"
    onAction = () => {
      currentMonthDate = currentMonthDate.plusMonths(1)
      updateMonthGrid()
    }
  }
  private val monthHeader = new HBox {
  children = Seq(prevMonthButton, monthLabel, nextMonthButton)
  spacing = 40
  alignment = Pos.Center
  style = "-fx-padding: 15 0 0 0;"
  }

  private val weekLabel = new Label {
    style = "-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;"
    prefWidth = 200
    alignment = Pos.Center
    val startOfWeek = currentWeekDate.`with`(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val endOfWeek = startOfWeek.plusDays(6)
    text = s"${startOfWeek.getMonth.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)} ${startOfWeek.getDayOfMonth} - " +
           s"${endOfWeek.getMonth.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)} ${endOfWeek.getDayOfMonth}, ${endOfWeek.getYear}"
  }
  private val prevWeekButton = new Button("\uD83E\uDC70") {
    style = "-fx-background-color: #55B7D0; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 10; -fx-font-weight: bold;"
    onAction = () => {
      currentWeekDate = currentWeekDate.minusDays(7)
      updateWeekGrid()
    }
  }
  private val nextWeekButton = new Button("\uD83E\uDC72") {
    style = "-fx-background-color: #55B7D0; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 10; -fx-font-weight: bold;"
    onAction = () => {
      currentWeekDate = currentWeekDate.plusDays(7)
      updateWeekGrid()
    }
  }
  private val weekHeader = new HBox {
    children = Seq(prevWeekButton, weekLabel, nextWeekButton)
    spacing = 40
    alignment = Pos.Center
  }

  private val monthView = new VBox {
    children = Seq(monthHeader, monthGridPane)
    spacing = 10
    alignment = Pos.Center
  }
  private val weekView = new VBox {
    children = Seq(weekHeader, weekGridPane)
    spacing = 10
    alignment = Pos.Center
  }

    private val baseStyle = "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 16px;"
    private val selectedStyle = " -fx-border-color: #39FF14; -fx-border-width: 0 0 2 0; -fx-font-weight: bold;"

  private val monthButton = new Button("Month") {
    focusTraversable = false
    style = baseStyle + selectedStyle
    onAction = () => selectedView.value = CalendarView.Month
  }
  private val weekButton = new Button("Week") {
    focusTraversable = false
    style = baseStyle
    onAction = () => selectedView.value = CalendarView.Week
  }
  private val viewSwitchBox = new HBox {
    children = Seq(monthButton, weekButton)
    alignment = Pos.Center
    spacing = 10
  }

  // Set up the BorderPane layout
  top = viewSwitchBox
  center = monthView // Default to month view

  selectedView.onChange { (_, _, newValue) =>
    newValue match
      case CalendarView.Month =>
        center = monthView
        monthButton.style = baseStyle + selectedStyle
        weekButton.style = baseStyle
      case CalendarView.Week  =>
        center = weekView
        weekButton.style = baseStyle + selectedStyle
        monthButton.style = baseStyle
  }

  // Initial population of the grids
  updateMonthGrid()
  updateWeekGrid()
  
  //Add listeners to automatically update grids after adding, editing or removing sessions
  SessionManager.addListener(() => updateWeekGrid())
  SessionManager.addListener(() => updateMonthGrid())

  def updateMonthGrid(): Unit =
    val firstDayOfMonth = currentMonthDate.withDayOfMonth(1)
    val startOfWeek = firstDayOfMonth.`with`(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val allSessions = SessionManager.getAllSessions

    monthGridPane.getChildren.clear()

    val weekdays = List("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    for (col <- 0 until 7) do
      val header = new Label(weekdays(col)) {
        style = "-fx-text-fill: white; -fx-font-size: 14px;"
      }
      monthGridPane.add(header, col, 0)
      GridPane.setHalignment(header, HPos.Center)

    for (row <- 1 until 7; col <- 0 until 7) do
      val date = startOfWeek.plusDays((row - 1) * 7 + col)
      val dayNumber = date.getDayOfMonth
      val isCurrentMonth = date.getMonth == currentMonthDate.getMonth
      val sessionsOnDay = allSessions.filter(_.date == date.toString)
      val sessionCount = sessionsOnDay.size
      val sessionNames = sessionsOnDay.map(_.location)

      val dayLabel = new Label(dayNumber.toString) {
        textFill = if (isCurrentMonth) Color.White else Color.Gray
      }
      val sessionLabels = ListBuffer[Label]()
      for i <- sessionNames do
        val sessionLabel = new Label(if (sessionCount > 0) then i else "") {
          style = "-fx-text-fill: #FF3DFF; -fx-font-size: 10px"
        }
        sessionLabels += sessionLabel
      val dayContainer = if (date == LocalDate.now && isCurrentMonth) then
        new StackPane {
          children = Seq(
            new Circle {
              radius = 10
              fill = Color.web("#FF3DFF")
            },
            dayLabel
          )
        }
      else
        dayLabel

      val dayBox = new HBox {
        children = Seq(dayContainer)
        alignment = Pos.TopLeft
      }

      val cell = new VBox {
        children = Seq(dayBox) ++ (if (date == LocalDate.now) then sessionLabels.take(2) else sessionLabels.take(3))
        alignment = Pos.TopLeft
        minWidth = 60
        minHeight = 70
        style = if !(isCurrentMonth) then
          "-fx-background-color: #000000; -fx-padding: 3; -fx-background-radius: 5;"
        else if (date == LocalDate.now) then
          "" +
            "-fx-background-color: #000000; -fx-padding: 3 0 0 3; -fx-background-radius: 5; -fx-border-color: #FF3DFF; -fx-border-width: 3; -fx-border-radius: 5;" else "-fx-background-color: #000000; -fx-padding: 3 0 0 6; -fx-background-radius: 5; -fx-border-color: #55B7D0; -fx-border-width: 2; -fx-border-radius: 5;"
      }
      monthGridPane.add(cell, col, row)
    end for

    monthLabel.text = currentMonthDate.getMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + currentMonthDate.getYear
  end updateMonthGrid

  def updateWeekGrid(): Unit =
    val startOfWeek = currentWeekDate.`with`(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val allSessions = SessionManager.getAllSessions

    weekGridPane.getChildren.clear()

    val weekdays = List("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    for (col <- 0 until 7) do
      val header = new Label(weekdays(col)) {
        style = "-fx-text-fill: white; -fx-font-size: 14px;"
      }
      weekGridPane.add(header, col, 0)
      GridPane.setHalignment(header, HPos.Center)

    for (col <- 0 until 7) do
      val date = startOfWeek.plusDays(col)
      val dayNumber = date.getDayOfMonth
      val sessionsOnDay = allSessions.filter(_.date == date.toString)
      val sessionCount = sessionsOnDay.size
      val sessionNames = sessionsOnDay.map(_.location)

      val sessionLabels = ListBuffer[Label]()
      for i <- sessionNames do
        val sessionLabel = new Label(if (sessionCount > 0) then i else "") {
          style = "-fx-text-fill: #FF3DFF; -fx-font-size: 12px"
        }
        sessionLabels += sessionLabel

      val dayLabel = new Label(dayNumber.toString) {
        textFill = Color.White
      }

      val dayContainer = if (date == LocalDate.now) then
        new StackPane {
          children = Seq(
            new Circle {
              radius = 15
              fill = Color.web("#FF3DFF")
            },
            dayLabel
          )
        }
      else
        dayLabel

      val dayBox = new HBox {
        children = Seq(dayContainer)
        alignment = Pos.TopLeft
      }

      val cell = new VBox {
        children = Seq(dayBox) ++ sessionLabels.take(5)
        alignment = Pos.TopLeft
        minWidth = 100
        minHeight = 120
        style = if (date == LocalDate.now) "-fx-background-color: #000000; -fx-border-color: #FF3DFF; -fx-border-width: 3; -fx-border-radius: 5; -fx-padding: 3 0 0 3; -fx-font-size: 16px; -fx-background-radius: 5;" else "-fx-background-color: #000000; -fx-border-color: #55B7D0; -fx-border-width: 2; -fx-border-radius: 5; -fx-padding: 6 0 0 10; -fx-font-size: 16px; -fx-background-radius: 5;"
      }
      weekGridPane.add(cell, col, 1)
    end for

    val endOfWeek = startOfWeek.plusDays(6)
    weekLabel.text = s"${startOfWeek.getMonth.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)} ${startOfWeek.getDayOfMonth} - " +
                     s"${endOfWeek.getMonth.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)} ${endOfWeek.getDayOfMonth}, ${endOfWeek.getYear}"
  end updateWeekGrid
}
