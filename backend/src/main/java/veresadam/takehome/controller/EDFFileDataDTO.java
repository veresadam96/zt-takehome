package veresadam.takehome.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import veresadam.takehome.domain.edfparseresult.EDFFileData;
import veresadam.takehome.domain.edfparseresult.EDFFileParseStatus;

@Getter
public class EDFFileDataDTO {
	private String fileName;
	private EDFFileParseStatus status;
	private String statusName;
	private String statusMessage;
	private String patientCode;
	private String patientName;
	private LocalDateTime startDateTime;
	private BigDecimal durationSec;
	private Integer annotations;
	private Integer signals;
	private List<EDFFileSignalDataDTO> signalData;
	private List<String> errors;

	public EDFFileDataDTO(EDFFileData data) {
		this.fileName = data.getFileName();
		this.status = data.getStatus();
		this.statusName = data.getStatus().getValue();
		this.errors = data.getErrors();
		if (data.getStatus() != EDFFileParseStatus.CORRUPTED) {
			this.patientCode = data.getPatientCode();
			this.patientName = data.getPatientName();
			this.startDateTime = data.getStartDateTime();
			this.durationSec = data.getDurationSec();
			this.annotations = data.getAnnotations();
			this.signals = data.getSignals();
			this.signalData = data.getSignalData().stream()
				.map(EDFFileSignalDataDTO::fromDomain)
				.toList();
		}
	}
}
