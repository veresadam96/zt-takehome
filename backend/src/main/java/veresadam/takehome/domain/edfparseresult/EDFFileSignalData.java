package veresadam.takehome.domain.edfparseresult;

import lombok.Getter;

@Getter
public class EDFFileSignalData {
	private String name;
	private String type;

	public EDFFileSignalData(
		String name,
		String type
	) {
		this.name = name;
		this.type = type;
	}
}
