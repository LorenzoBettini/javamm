/**
 * 
 */
package javamm.ui.wizard;

import java.nio.charset.StandardCharsets;
import java.util.Iterator;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.xtext.ui.util.PluginProjectFactory;

/**
 * Avoids putting plugin.xml in the build.properties, since we won't use
 * that in our projects; we also expose some protected methods that we use
 * in our wizards.
 * 
 * @author Lorenzo Bettini
 *
 */
public class PluginProjectFactoryCustom extends PluginProjectFactory {

	public PluginProjectFactoryCustom() {
		setProjectDefaultCharset(StandardCharsets.UTF_8.name());
		// compile to the same output folder used by Maven/Tycho
		setDefaultOutput("target/classes");
	}

	@Override
	protected void createBuildProperties(IProject project, IProgressMonitor progressMonitor) {
		createBuildProperties(project, getContentsForBuildProperties().toString(), progressMonitor);
	}

	public void createBuildProperties(IProject project, String contents, IProgressMonitor progressMonitor) {
		createFile("build.properties", project, contents, progressMonitor);
	}

	public StringBuilder getContentsForBuildProperties() {
		final StringBuilder content = new StringBuilder("source.. = ");
		for (final Iterator<String> iterator = folders.iterator(); iterator.hasNext();) {
			content.append(iterator.next()).append('/');
			if (iterator.hasNext()) {
				content.append(",\\\n");
				// source.. =
				content.append("          ");
			}
		}
		content.append("\n");
		content.append("bin.includes = META-INF/,\\\n");
		content.append("               .");
		return content;
	}

	public IFile createFileInContainer(String name, IContainer container, String content, IProgressMonitor progressMonitor) {
		return super.createFile(name, container, content, progressMonitor);
	}

	public void createFolder(IFolder folder) {
		super.createRecursive(folder);
	}
}
