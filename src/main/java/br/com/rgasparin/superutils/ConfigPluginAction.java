package br.com.rgasparin.superutils;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.Messages;

public class ConfigPluginAction extends AnAction {

    public ConfigPluginAction() {
        super("Modifier le dossier de destination");
    }

    @Override
    public void actionPerformed(AnActionEvent e) {
        PropertiesComponent props = PropertiesComponent.getInstance();
        String currentTarget = props.getValue("webapp.copy.target", "");

        // Exibe a pasta atual como valor inicial
        String newTarget = Messages.showInputDialog(
                e.getProject(),
                "Saisissez le nouveau chemin du dossier de destination.:",
                "Modifier le Dossier de Destination",
                Messages.getQuestionIcon(),
                currentTarget,   // valor inicial
                null             // sem validador extra
        );

        if (newTarget != null && !newTarget.isBlank()) {
            props.setValue("webapp.copy.target", newTarget);
            Messages.showInfoMessage(
                    e.getProject(),
                    "Nouveau dossier de destination défini: " + newTarget,
                    "Succes"
            );
        }
    }
}