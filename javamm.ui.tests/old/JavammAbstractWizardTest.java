package javamm.ui.tests;

import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.XtextRunner;
import org.eclipse.xtext.ui.testing.AbstractWorkbenchTest;
import org.junit.runner.RunWith;

@RunWith(XtextRunner.class)
@InjectWith(JavammUiInjectorProvider.class)
public abstract class JavammAbstractWizardTest extends AbstractWorkbenchTest {

	/**
	 * Create the wizard dialog, open it and press Finish.
	 */
	protected int createAndFinishWizardDialog(Wizard wizard) {
		var dialog = new WizardDialog(wizard.getShell(), wizard) {
			@Override
			public int open() {
				var thread = new Thread(() -> {
					try {
						// wait for the shell to become active
						for (int attempt = 0; getShell() == null && attempt < 5; attempt++) {
							System.out.println("Waiting for shell to become active");
							Thread.sleep(5000);
						}
						getShell().getDisplay().syncExec(() -> {
							System.out.println("perform finish");
							//finishPressed();
							wizard.performFinish();
							System.out.println("finish performed");
							System.out.println("closing shell");
							getShell().close();
						});
						for (int attempt = 0; getShell() != null && attempt < 5; attempt++) {
							System.out.println("Waiting for shell to be disposed");
							Thread.sleep(5000);
						}
					} catch (InterruptedException interrupted) {
						Thread.currentThread().interrupt();
					}
				}, "Press Finish");
				thread.start();
				return super.open();
			}
		};
		return dialog.open();
	}
}
