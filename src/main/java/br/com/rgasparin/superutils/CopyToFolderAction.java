package br.com.rgasparin.superutils;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;


public class CopyToFolderAction extends AnAction {

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jsp", "css", "js", "html");


    public CopyToFolderAction() {
        super("Copy files to Server");
    }

    @Override
    public void actionPerformed(AnActionEvent e) {
        VirtualFile file = e.getData(CommonDataKeys.VIRTUAL_FILE);
        if (file != null) {
            // Recupera pasta destino salva
            PropertiesComponent props = PropertiesComponent.getInstance();
            String savedTarget = props.getValue("webapp.copy.target");

            String targetRoot;
            if (savedTarget != null && !savedTarget.isBlank()) {
                targetRoot = savedTarget;
            } else {
                targetRoot = Messages.showInputDialog(
                        e.getProject(),
                        "Saisissez le chemin du dossier de destination:",
                        "Copier sur le serveur",
                        Messages.getQuestionIcon()
                );
                if (targetRoot != null && !targetRoot.isBlank()) {
                    props.setValue("webapp.copy.target", targetRoot); // grava para uso futuro
                } else {
                    return; // usuário cancelou
                }
            }

            try {
                Path sourcePath = Path.of(file.getPath()).normalize();
                Path suffix = Path.of("src", "main", "webapp");
                Path webappRoot = sourcePath.getParent();

                while (webappRoot != null && !webappRoot.endsWith(suffix)) {
                    webappRoot = webappRoot.getParent();
                }

                if (webappRoot == null) {
                    Messages.showErrorDialog(
                            e.getProject(),
                            "Le fichier n’est pas dans le dossier webapp.\n" + sourcePath,
                            "Erreur"
                    );
                    return;
                }

                Path relativePath = webappRoot.relativize(sourcePath);

                String ext = getExtension(sourcePath.getFileName().toString());
                if (!ALLOWED_EXTENSIONS.contains(ext)) {
                    Messages.showErrorDialog(
                            e.getProject(),
                            "Uniquement les fichiers JSP, CSS, JS et HTML peuvent être copiés.",
                            "Erreur"
                    );
                    return;
                }

                Path targetPath = Path.of(targetRoot).resolve(relativePath);
                Files.createDirectories(targetPath.getParent());
                Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);

                Messages.showInfoMessage(
                        e.getProject(),
                        "Fichier copié vers: " + targetPath,
                        "Succes"
                );
            } catch (IOException ex) {
                Messages.showErrorDialog(
                        e.getProject(),
                        "Erreur lors de la copie: " + ex.getMessage(),
                        "Erreur"
                );
            }
        }
    }

    private String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex == -1) ? "" : filename.substring(dotIndex + 1).toLowerCase();
    }
}
