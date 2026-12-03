package javamm.ui.wizard;

import org.eclipse.osgi.util.NLS;

public class Messages extends NLS {
	private static final String BUNDLE_NAME = "javamm.ui.wizard.messages"; //$NON-NLS-1$
	
	public static String JavammExampleProjectTemplate_Label;
	public static String JavammExampleProjectTemplate_Description;
	
	static {
	// initialize resource bundle
	NLS.initializeMessages(BUNDLE_NAME, Messages.class);
	}
	
	private Messages() {
	}
}
