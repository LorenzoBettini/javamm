package javamm.ui.tests;

import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.createFile;
import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.fullBuild;
import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.monitor;
import static org.eclipse.xtext.ui.testing.util.IResourcesSetupUtil.waitForBuild;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.IPath;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.ui.testing.AbstractWorkbenchTest;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javamm.selfassessment.builder.builder.JavammSelfAssessmentNature;
import javamm.tests.utils.ui.PluginProjectHelper;
import javamm.tests.utils.ui.ProjectImportUtil;

@RunWith(XtextRunner.class)
@InjectWith(JavammUiInjectorProvider.class)
public class JavammSelfAssessmentBuilderTest extends AbstractWorkbenchTest {
	private static final String TEST_PROJECT = "javamm.ui.tests.selfassessment.project";
	private static final String TEST_TEACHER_PROJECT = TEST_PROJECT + JavammSelfAssessmentNature.TEACHER_PROJECT_SUFFIX;
	private static final String TEST_STUDENT_PROJECT = TEST_PROJECT + JavammSelfAssessmentNature.STUDENT_PROJECT_SUFFIX;
	private static final String SOLUTION = JavammSelfAssessmentNature.STUDENT_PROJECT_SOLUTION_PATH;

	private IProject studentProject;
	private IProject teacherProject;

	@Override
	@Before
	public void setUp() throws Exception {
		super.setUp();
		studentProject = ProjectImportUtil.importProject(TEST_STUDENT_PROJECT);
		teacherProject = ProjectImportUtil.importProject(TEST_TEACHER_PROJECT);
	}

	@Test
	public void testFullBuild() throws Exception {
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example.sub", "ExampleSub", "");
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example", "Example", "");
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "", "AnotherExample", "");
		fullBuild();
		assertFileExists(getFileFromSolutionPath("example/sub/ExampleSub.class"));
		assertFileExists(getFileFromSolutionPath("example/Example.class"));
		assertFileExists(getFileFromSolutionPath("AnotherExample.class"));
	}

	@Test
	public void testIncrementalBuild() throws Exception {
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example.sub", "ExampleSub", "");
		waitForBuild();
		assertFileExists(getFileFromSolutionPath("example/sub/ExampleSub.class"));
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "", "AnotherExample", "");
		waitForBuild();
		assertFileExists(getFileFromSolutionPath("AnotherExample.class"));
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example", "Example", "");
		waitForBuild();
		assertFileExists(getFileFromSolutionPath("example/Example.class"));
	}

	@Test
	public void testSolutionFolderContentsRemovedBeforeCopyingClassFiles() throws Exception {
		var solutionFolder = studentProject.getFolder(SOLUTION);
		var file = solutionFolder.getFile("foo");
		createFile(file.getFullPath(), "");
		assertTrue(file.exists());

		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example.sub", "ExampleSub", "");
		waitForBuild();
		// the solution folder should have been emptied before copying the .class files
		assertFalse(file.exists());
	}

	@Test
	public void testRemoval() throws Exception {
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example.sub", "ExampleSub", "");
		waitForBuild();
		assertFileExists(getFileFromSolutionPath("example/sub/ExampleSub.class"));
		getFileFromTeacherSourcePath("example/sub/ExampleSub.java").delete(true, monitor());
		waitForBuild();
		assertFileDoesNotExist(getFileFromSolutionPath("example/sub/ExampleSub.class"));
	}

	@Test
	public void testRemovalOfAnAlreadyRemovedFile() throws Exception {
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example.sub", "ExampleSub", "");
		waitForBuild();
		// we manually remove it
		var classFile = getFileFromSolutionPath("example/sub/ExampleSub.class");
		assertFileExists(classFile);
		classFile.delete(true, monitor());
		assertFileDoesNotExist(classFile);
		getFileFromTeacherSourcePath("example/sub/ExampleSub.java").delete(true, monitor());
		// to test that we check for file existance before removal in our builder
		waitForBuild();
		assertFileDoesNotExist(getFileFromSolutionPath("example/sub/ExampleSub.class"));
	}

	@Test
	public void testOriginalJavammFileIsNotCopied() throws Exception {
		createSimpleJavammFile(TEST_TEACHER_PROJECT, "javamm", "Example",
				"""
				int m() {
					return 0;
				}
				""");
		waitForBuild();
		assertFileExists(getFileFromSolutionPath("javamm/Example.class"));
		assertEquals(1, getFolderFromSolutionPath("javamm").members().length);
	}

	@Test
	public void testChangeOfJavammFile() throws Exception {
		createSimpleJavammFile(TEST_TEACHER_PROJECT, "javamm", "Example",
				"""
				int m() {
					return 0;
				}
				""");
		waitForBuild();
		assertFileExists(getFileFromSolutionPath("javamm/Example.class"));
		createSimpleJavammFile(TEST_TEACHER_PROJECT, "javamm", "Example",
				"""
				int m2() {
					return 0;
				}
				""");
		waitForBuild();
		assertFileExists(getFileFromSolutionPath("javamm/Example.class"));
	}

	@Test
	public void testCreatingFileInTeacherProjectFixesProblemsInStudentProject() throws Exception {
		createSimpleJavaFile(TEST_STUDENT_PROJECT, "excercise", "ExampleExcercise",
				"""
				// this must be defined in the teacher's project
				example.ExampleSolution solution = null;
				""");

		waitForBuild();
		// ExampleSolution is not yet defined
		PluginProjectHelper.assertErrors("example cannot be resolved to a type");

		// create the solution in the teacher's project
		createSimpleJavaFile(TEST_TEACHER_PROJECT, "example", "ExampleSolution", "");

		// we wait for the .class file to be copied in the student's project
		waitForBuild();
		// we wait for the student's project to be recompiled
		waitForBuild();
		// now the solution .class should have been copied in the student's project
		PluginProjectHelper.assertNoErrors();
	}

	@Test
	public void testCreatingJavammFileInTeacherProjectFixesProblemsInStudentProject() throws Exception {
		createSimpleJavaFile(TEST_STUDENT_PROJECT, "excercise", "ExampleExcercise",
				"""
				// this must be defined in the teacher's project
				javamm.ExampleSolution solution = null;
				""");

		waitForBuild();
		// ExampleSolution is not yet defined
		// apparently when running with Maven/Tycho the complete missing type,
		// javamm.ExampleSolution
		// is not printed, but only
		// javamm
		// when running from Eclipse is the other way round
		// by only checking the last part of the error we should be fine in both cases
		PluginProjectHelper.assertErrorsContains("cannot be resolved to a type");

		// create the solution in the teacher's project
		createSimpleJavammFile(TEST_TEACHER_PROJECT, "javamm", "ExampleSolution", "");

		// we wait for the .class file to be copied in the student's project
		waitForBuild();
		// we wait for the student's project to be recompiled
		waitForBuild();
		// now the solution .class should have been copied in the student's project
		PluginProjectHelper.assertNoErrors();
	}

	private void createSimpleJavaFile(String projectName, String packageName, String className, String contents)
			throws Exception {
		var packageDeclaration = packageName.isEmpty() ? "" : "package " + packageName + ";";
		createFile(sourceFilePath(projectName, packageName, className + ".java"), """
			%s

			public class %s {
				%s
			}
			""".formatted(packageDeclaration, className, contents));
	}

	private void createSimpleJavammFile(String projectName, String packageName, String className, String contents)
			throws Exception {
		createFile(sourceFilePath(projectName, packageName, className + ".javamm"), contents);
	}

	private IPath sourceFilePath(String projectName, String packageName, String fileName) {
		return IPath.fromPortableString(projectName).append("src")
			.append(packageName.replace('.', '/')).append(fileName);
	}

	private IFile getFileFromSolutionPath(String path) {
		return studentProject.getFolder(SOLUTION).getFile(path);
	}

	private IFolder getFolderFromSolutionPath(String path) {
		return studentProject.getFolder(IPath.fromPortableString(SOLUTION).append(path));
	}

	private IFile getFileFromTeacherSourcePath(String path) {
		return teacherProject.getFile(IPath.fromPortableString("src").append(path));
	}

	private void assertFileExists(IFile file) {
		assertTrue("file does not exist: " + file.getFullPath(), file.exists());
	}

	private void assertFileDoesNotExist(IFile file) {
		assertFalse("file does exist: " + file.getFullPath(), file.exists());
	}
}
