/**
 * 
 */
package javamm.ui.wizard.selfassessment;

import org.eclipse.ui.dialogs.WizardNewProjectCreationPage;
import org.eclipse.xtext.ui.wizard.DefaultProjectInfo;
import org.eclipse.xtext.ui.wizard.IExtendedProjectInfo;
import org.eclipse.xtext.ui.wizard.XtextNewProjectWizard;

import com.google.inject.Inject;

import javamm.selfassessment.builder.builder.JavammSelfAssessmentNature;

/**
 * We need to redefine it just to change titles, descriptions and project names.
 * 
 * @author Lorenzo Bettini
 *
 */
public class JavammNewSelfAssessmentProjectWizard extends XtextNewProjectWizard {

	private WizardNewProjectCreationPage mainPage;

	@Inject
	public JavammNewSelfAssessmentProjectWizard(JavammSelfAssessmentProjectCreator projectCreator) {
		super(projectCreator);
		setWindowTitle("New Java-- Self-Assessment Projects");
	}

	@Override
	public void addPages() {
		mainPage = new WizardNewProjectCreationPage("basicNewProjectPage");
		mainPage.setTitle("Java-- Self-Assessment Projects");
		mainPage.setDescription("Create a new Java-- self-assessment project set.");
		addPage(mainPage);
	}

	@Override
	protected IExtendedProjectInfo getProjectInfo() {
		IExtendedProjectInfo projectInfo = new DefaultProjectInfo();
		projectInfo.setProjectName(getMainPageProjectName() + JavammSelfAssessmentNature.STUDENT_PROJECT_SUFFIX);
		if (!mainPage.useDefaults()) {
			projectInfo.setLocationPath(mainPage.getLocationPath());
		}
		return projectInfo;
	}

	protected String getMainPageProjectName() {
		return mainPage.getProjectName();
	}
}
