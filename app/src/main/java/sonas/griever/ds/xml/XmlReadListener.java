package sonas.griever.ds.xml;

import java.io.File;

public interface XmlReadListener {

	void OnReadFinish(File file, Object... obj);

}
