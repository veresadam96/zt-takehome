package veresadam.takehome.domain.edfparseresult;

import java.util.List;

/**
 * Extending class for {@link EDFFileData}, representing corrupted parse states.
 */
public class EDFCorruptedFileData extends EDFFileData {
	public EDFCorruptedFileData(
		String fileName,
		String message
	) {
		super();
		this.fileName = fileName;
		this.status = EDFFileParseStatus.CORRUPTED;
		this.errors = List.of(message);
	}
}
