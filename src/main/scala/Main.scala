package GUI

import GUI.Main.stage
import controller.*
import model.*
import play.api.libs.json.*
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.layout.Pane
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle
import storage.*

import java.io.*

object Main extends JFXApp3:

  def start() =

    stage = new JFXApp3.PrimaryStage:
      title = "UniqueProjectName"
      width = 600
      height = 450

    val root = Pane()

    val scene = Scene(parent = root)
    stage.scene = scene

    val rectangle = new Rectangle:
      x = 275
      y = 175
      width = 50
      height = 50
      fill = Blue

    root.children += rectangle

    val session_1 = Session("777", "2025-02-17", 150, "KA Tammisto", false, List())
    SessionManager.addSesssion(session_1)


    println(SessionManager.getAllSessions)
    println(SessionManager.getSessionsInDateRange("2025-02-17", "2025-02-15"))


  end start

end Main

