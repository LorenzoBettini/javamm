package javamm.ui.wizard;

import org.eclipse.xtext.ui.wizard.template.TemplateNewProjectWizard;

public class JavammNewProjectWizardCustom extends TemplateNewProjectWizard {

	public JavammNewProjectWizardCustom() {
		setWindowTitle("New Java-- Project");
	}

	@Override
	public void addPages() {
		super.addPages();
		mainPage.setTitle("Java-- Project");
		mainPage.setDescription("Create a new Java-- project.");
		templatePage.setTitle("Java-- Project");
		templatePage.setDescription("Select a Java-- project template.");
	}
}
