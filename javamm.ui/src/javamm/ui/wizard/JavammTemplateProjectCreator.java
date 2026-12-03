package javamm.ui.wizard;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.xtext.ui.wizard.template.DefaultTemplateProjectCreator;

public class JavammTemplateProjectCreator extends DefaultTemplateProjectCreator {

	@Override
	public IFile getResult() {
		IFile example = ResourcesPlugin.getWorkspace().getRoot()
				.getProject(getProjectInfo().getProjectName())
				.getFile(JavammExampleProjectTemplate.HELLO_WORLD_PATH);
		return example.exists() ? example : null;
	}
}
