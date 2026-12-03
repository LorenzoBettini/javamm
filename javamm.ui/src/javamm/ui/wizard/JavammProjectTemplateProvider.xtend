package javamm.ui.wizard

import org.eclipse.jdt.core.JavaCore
import org.eclipse.xtext.ui.XtextProjectHelper
import org.eclipse.xtext.ui.wizard.template.IProjectGenerator
import org.eclipse.xtext.ui.wizard.template.IProjectTemplateProvider
import org.eclipse.xtext.ui.wizard.template.ProjectTemplate

class JavammProjectTemplateProvider implements IProjectTemplateProvider {
	override getProjectTemplates() {
		#[new JavammExampleProjectTemplate]
	}
}

@ProjectTemplate(
	label="Java-- Example Project",
	icon="project_template.png",
	description="<p>A Java-- project with a runnable HelloWorld program.</p>"
)
final class JavammExampleProjectTemplate {
	public static val HELLO_WORLD_PATH = "src/javamm/HelloWorld.javamm"

	override generateProjects(IProjectGenerator generator) {
		generator.generate(new PluginProjectFactoryCustom => [
			withPluginXml = false
			projectName = projectInfo.projectName
			location = projectInfo.locationPath
			projectNatures += #[JavaCore.NATURE_ID, "org.eclipse.pde.PluginNature", XtextProjectHelper.NATURE_ID]
			builderIds += #[JavaCore.BUILDER_ID, "org.eclipse.pde.ManifestBuilder",
				"org.eclipse.pde.SchemaBuilder", XtextProjectHelper.BUILDER_ID]
			requiredBundles += "javamm.runtime"
			importedPackages += #["org.apache.log4j", "org.apache.commons.logging"]
			folders += #["src", "src-gen"]
			addFile(HELLO_WORLD_PATH, '''
				/*
				 * This is an example of Javamm program
				 */

				/**
				 * This is a function definition
				 */
				void sayHelloWorld(String m) {
					System.out.println(m);
				}

				// this is the main program
				sayHelloWorld("Hello world!");
			''')
		])
	}
}
