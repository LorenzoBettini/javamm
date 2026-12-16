package javamm.tests.utils.ui;

import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.createFolder;
import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.monitor;
import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.root;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.jdt.core.IClasspathEntry;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.xtext.ui.XtextProjectHelper;
import org.eclipse.xtext.ui.testing.util.JavaProjectSetupUtil;
import org.eclipse.xtext.ui.util.PluginProjectFactory;

import com.google.inject.Inject;
import com.google.inject.Provider;

import javamm.selfassessment.builder.builder.JavammSelfAssessmentBuilder;
import javamm.selfassessment.builder.builder.JavammSelfAssessmentNature;

public class OldPluginProjectHelper {
	private static final List<String> DEFAULT_BUILDER_IDS = List.of(
		JavaCore.BUILDER_ID, "org.eclipse.pde.ManifestBuilder", "org.eclipse.pde.SchemaBuilder",
		XtextProjectHelper.BUILDER_ID);
	private static final List<String> DEFAULT_NATURE_IDS = List.of(
		JavaCore.NATURE_ID, "org.eclipse.pde.PluginNature", XtextProjectHelper.NATURE_ID);
	private static final List<String> DEFAULT_REQUIRED_BUNDLES = List.of("javamm.runtime");

	@Inject
	private Provider<PluginProjectFactory> projectFactoryProvider;

	public IJavaProject createJavammPluginProject(String projectName) throws CoreException {
		return createJavaPluginProject(projectName, DEFAULT_REQUIRED_BUNDLES);
	}

	public IJavaProject createJavammStudentProject(String projectPrefix)
			throws CoreException, InvocationTargetException, InterruptedException {
		var requiredBundles = new ArrayList<>(DEFAULT_REQUIRED_BUNDLES);
		requiredBundles.add("org.junit");
		var project = createJavaPluginProject(
			projectPrefix + JavammSelfAssessmentNature.STUDENT_PROJECT_SUFFIX, requiredBundles);
		var solutionFolder = createFolder(project.getPath().append(JavammSelfAssessmentNature.STUDENT_PROJECT_SOLUTION_PATH));
		var classpath = new ArrayList<>(Arrays.asList(project.getRawClasspath()));
		classpath.add(JavaCore.newLibraryEntry(solutionFolder.getFullPath(), null, null));
		project.setRawClasspath(classpath.toArray(IClasspathEntry[]::new), monitor());
		return project;
	}

	public IJavaProject createJavammTeacherProject(String projectPrefix) throws CoreException {
		var builders = new ArrayList<>(DEFAULT_BUILDER_IDS);
		builders.add(JavammSelfAssessmentBuilder.BUILDER_ID);
		var natures = new ArrayList<>(DEFAULT_NATURE_IDS);
		natures.add(JavammSelfAssessmentNature.NATURE_ID);
		return createJavaPluginProject(projectPrefix + JavammSelfAssessmentNature.TEACHER_PROJECT_SUFFIX,
			DEFAULT_REQUIRED_BUNDLES, List.of(), builders, natures);
	}

	public IJavaProject createJavaPluginProject(String projectName, List<String> requiredBundles) throws CoreException {
		return createJavaPluginProject(projectName, requiredBundles, List.of());
	}

	public IJavaProject createJavaPluginProject(String projectName, List<String> requiredBundles,
			List<String> exportedPackages) throws CoreException {
		return createJavaPluginProject(projectName, requiredBundles, exportedPackages,
			DEFAULT_BUILDER_IDS, DEFAULT_NATURE_IDS);
	}

	public IJavaProject createJavaPluginProject(String projectName, List<String> requiredBundles,
			List<String> exportedPackages, List<String> builderIds, List<String> natureIds) throws CoreException {
		var factory = projectFactoryProvider.get();
		factory.setProjectName(projectName);
		factory.addFolders(List.of("src", "src-gen"));
		factory.addBuilderIds(builderIds.toArray(String[]::new));
		factory.addProjectNatures(natureIds.toArray(String[]::new));
		factory.addRequiredBundles(requiredBundles);
		factory.addExportedPackages(exportedPackages);
		var project = factory.createProject(new NullProgressMonitor(), null);
		JavaCore.create(project);
		return JavaProjectSetupUtil.findJavaProject(projectName);
	}

	public void assertNoErrors() throws CoreException {
		var markers = getErrorMarkers();
		assertEquals("unexpected errors:\n" + formatMessages(markers), 0, markers.size());
	}

	public void assertErrors(CharSequence expected) throws CoreException {
		assertEqualsStrings(expected, formatMessages(getErrorMarkers()));
	}

	public void assertErrorsContains(CharSequence expected) throws CoreException {
		var messages = formatMessages(getErrorMarkers());
		assertTrue("""
			expected: %s not found in
			%s
			""".formatted(expected, messages), messages.contains(expected));
	}

	public List<IMarker> getErrorMarkers() throws CoreException {
		return Arrays.stream(root().findMarkers(IMarker.PROBLEM, true, IResource.DEPTH_INFINITE))
			.filter(marker -> marker.getAttribute(IMarker.SEVERITY, IMarker.SEVERITY_INFO) == IMarker.SEVERITY_ERROR)
			.toList();
	}

	private String formatMessages(List<IMarker> markers) {
		return markers.stream().map(marker -> marker.getAttribute(IMarker.MESSAGE, "null"))
			.collect(Collectors.joining("\n"));
	}

	protected void assertEqualsStrings(CharSequence expected, CharSequence actual) {
		assertEquals(expected.toString().replace("\r\n", "\n"), actual.toString().replace("\r\n", "\n"));
	}
}
