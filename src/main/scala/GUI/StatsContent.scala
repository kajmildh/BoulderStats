package GUI

import app.dropShadow
import controller.{AverageDifficultyCalculator, DataController, HighestGradeCalculator, SessionDurationCalculator, SessionManager, StatCalculator, TotalSessionsCalculator}
import model.FilterCriteria
import scalafx.scene.layout.{HBox, Priority, VBox}
import scalafx.scene.control.{Button, ComboBox, TextField}
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.Includes.*
import java.time.LocalDate
import java.time.format.{DateTimeFormatter, DateTimeParseException}

class StatsContent extends HBox {
  style = "-fx-background-color: transparent; -fx-padding: 10px;"
  spacing = 20

  private val validStyle = "-fx-background-color: white; -fx-text-fill: black;"
  private val invalidStyle = "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: red; -fx-border-width: 2;"
  private val errorTextStyle = "-fx-font-size: 12px; -fx-fill: #FF5555; -fx-effect: dropshadow(gaussian, #000000, 2, 0, 0, 1);"

  // Date fields with validation styles
  val startDateField = new TextField {
    promptText = "Start Date (YYYY-MM-DD)"
    style = validStyle
  }
  val endDateField = new TextField {
    promptText = "End Date (YYYY-MM-DD)"
    style = validStyle
  }

  val startDateError = new Text("") { style = errorTextStyle }
  val endDateError = new Text("") { style = errorTextStyle }

  val startDateVBox = new VBox {
    spacing = 2
    children = Seq(startDateField, startDateError)
  }
  val endDateVBox = new VBox {
    spacing = 2
    children = Seq(endDateField, endDateError)
  }

  val statCombo = new ComboBox[String](Seq(
    "Total Sessions",
    "Session Duration",
    "Highest Grade Climbed",
    "Average Grade"
  )) {
    promptText = "Choose a statistic"
    style = "-fx-background-color: white;"
    value = "Total Sessions"
  }

  val resultText = new Text("") {
    style = "-fx-font-size: 20px; -fx-fill: #BE3DFF;"
  }

  val calculateButton = new Button("Calculate") {
    style = "-fx-background-color: #BE3DFF; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10;"
    onAction = () => calculateStat()
  }

  // Left side: Filters, stat selection, and numerical result
  val leftPane = new VBox {
    spacing = 20
    alignment = Pos.TopLeft
    style = "-fx-background-color: linear-gradient(to bottom, #122230, #0E1A25); -fx-padding: 10px; -fx-background-radius: 10;"
    effect = dropShadow
    prefWidth = 250 // Fixed width to balance with right pane

    children = Seq(
      new Text("Statistics") {
        style = "-fx-font-size: 24px; -fx-fill: white; -fx-font-weight: bold;"
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Date Range") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          }, startDateVBox,
          endDateVBox
        )
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Select Statistic") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          },
          statCombo,
          calculateButton
        )
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Result") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          },
          resultText
        )
      }
    )
  }

  val chart = new CustomLineChart {
    prefWidth = 400
    prefHeight = 400
  }

  val chartTitle = new Text(Option(statCombo.value.value).getOrElse("")) {
        style = "-fx-font-size: 20px; -fx-fill: white;"
  }

  // Right side: Custom Line Chart
  val rightPane = new VBox {
    alignment = Pos.Center
    style = "-fx-background-color: linear-gradient(to bottom, #122230, #0E1A25); -fx-padding: 10px; -fx-background-radius: 10;"
    effect = dropShadow
    minWidth = 450
    minHeight = 450
    children = Seq(chartTitle, chart)
    vgrow = Priority.Always
  }

  children = Seq(leftPane, rightPane)
  HBox.setHgrow(rightPane, Priority.Always) // Allow right pane to expand

  private val statCalculators = Map(
    "Total Sessions" -> TotalSessionsCalculator,
    "Session Duration" -> SessionDurationCalculator,
    "Highest Grade Climbed" -> HighestGradeCalculator,
    "Average Grade" -> AverageDifficultyCalculator
  )

  private def isValidDate(date: String): Boolean =
    try
      val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
      val parsedDate = LocalDate.parse(date, formatter)
      val formattedBack = parsedDate.format(formatter)
      date == formattedBack
    catch
      case _: DateTimeParseException => false
  end isValidDate
  
  //Add listener to automatically update stats when adding, editing or removing session
  SessionManager.addListener(() => calculateStat())

  private def calculateStat(): Unit =
    startDateField.style = validStyle
    endDateField.style = validStyle
    startDateError.text = ""
    endDateError.text = ""

    var isValid = true

    // Validate start date
    val startDateText = startDateField.text.value.trim
    if (startDateText.nonEmpty && !isValidDate(startDateText)) then
      startDateField.style = invalidStyle
      startDateError.text = "Invalid date format"
      isValid = false

    // Validate end date
    val endDateText = endDateField.text.value.trim
    if (endDateText.nonEmpty && !isValidDate(endDateText)) then
      endDateField.style = invalidStyle
      endDateError.text = "Invalid date format"
      isValid = false

    val selectedStatOpt = Option(statCombo.value.value)
    (selectedStatOpt, isValid) match {
      case (Some(selectedStat), true) =>
        val startDate = Option(startDateField.text.value.trim).filter(_.nonEmpty)
        val endDate = Option(endDateField.text.value.trim).filter(_.nonEmpty)
        val criteria = FilterCriteria(startDate = startDate, endDate = endDate)
        val filteredSessions = DataController.getFilteredSessions(criteria).sortBy(_.date)
        val calculator = statCalculators(selectedStat)
        val overall = selectedStat match {
          case "Total Sessions" => calculator.overallValue(filteredSessions)
          case "Session Duration" => calculator.overallValue(filteredSessions)
          case "Highest Grade Climbed" => calculator.overallValue(filteredSessions)
          case "Average Grade" => calculator.overallValue(filteredSessions)
        }
        val chartData = calculator.chartData(filteredSessions)
        resultText.text = overall
        chart.setData(chartData, "Date", selectedStat match
          case "Total Sessions" => "Total Sessions (cumulative)"
          case "Session Duration" => "Session Duration (min)"
          case "Highest Grade Climbed" => "Highest Grade Per Session (Font)"
          case "Average Grade" => "Average Grade Per Session (Font)")
        chartTitle.text = selectedStatOpt.getOrElse("")
      case (Some(_), false) =>
        resultText.text = "Invalid date filters"
        chart.setData(Seq.empty, "", "")
        chartTitle.text = ""
      case (None, _) =>
        resultText.text = "Please select a statistic"
        chart.setData(Seq.empty, "", "")
        chartTitle.text = ""
    }
  end calculateStat
}