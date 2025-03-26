package GUI

import app.dropShadow
import controller.SessionManager
import model.{Route, Session}
import scalafx.scene.layout.VBox
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.scene.control.Button
import scalafx.Includes.*


class HomeContent extends VBox:
  alignment = Pos.Center
  spacing = 20
  style = "-fx-background-color: linear-gradient(to bottom, #3D1F7A, #22224F); -fx-padding: 20px;"
  effect = dropShadow

  val newSessionButton = new Button("➕ New Session"):
    style = "-fx-background-color: #000000; -fx-border-color: #FFFFFF; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10;"
    onAction = () =>
      val form = new NewSessionForm((session: Session) => {
        SessionManager.addSesssion(session) match
          case Some(true) => println(s"Session ${session.id} saved successfully!")
          case Some(false) => println("Failed to save session.")
          case None => println("Unexpected error while saving session.")
      })
      form.showForm()

  val homeText = new Text("🏠 Home Page"):
    style = "-fx-font-size: 24px; -fx-fill: white;"

  children = Seq(
    homeText,
    newSessionButton
  )
end HomeContent