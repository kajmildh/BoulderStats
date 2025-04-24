package app

import scalafx.application.JFXApp3
import scalafx.beans.property.ObjectProperty
import scalafx.scene.Scene
import scalafx.scene.layout.BorderPane
import scalafx.scene.paint.Color
import scalafx.Includes.*
import GUI.{CalendarContent, HomeContent, NavigationBar, StatsTabContent}
import scalafx.scene.effect.DropShadow

enum Scenes:
  case Home, Calendar, StatsTab
  
val dropShadow = new DropShadow:
      radius = 5
      offsetX = 0
      offsetY = 4
      color = Color.web("#000000", 0.17)

object BoulderStats extends JFXApp3:
  override def start(): Unit =
    val selectedScene = ObjectProperty(Scenes.Home)

    val mainLayout = new BorderPane:
      style = "-fx-background-color: #23405C;"


    mainLayout.bottom = NavigationBar(selectedScene)

    lazy val homeContent: HomeContent = new HomeContent
    lazy val calendarContent: CalendarContent = new CalendarContent
    lazy val statsTabContent: StatsTabContent = new StatsTabContent

    mainLayout.center = homeContent

    selectedScene.onChange ( (_, _, newValue) =>
      newValue match
        case Scenes.Home     => mainLayout.center = homeContent
        case Scenes.Calendar => mainLayout.center = calendarContent
        case Scenes.StatsTab    => mainLayout.center = statsTabContent
    )

    stage = new JFXApp3.PrimaryStage:
      title = "BoulderStats"
      width = 900
      height = 750
      scene = new Scene:
        fill = Color.web("#23405C")
        root = mainLayout

end BoulderStats