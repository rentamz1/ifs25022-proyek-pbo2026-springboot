package org.delcom.ifs25022springbootmotocareai.domain.entity;

import java.util.List;

public record AiMechanicDiagnosis(String komponenTerkait, String tingkatUrgensi, String analisisKerusakan,
                                  SparePartRecommendation bestPickSparepart,
                                  List<SparePartRecommendation> alternatifSparepart,
                                  List<SparePartRecommendation> rekomendasiAlatAksesori) {
}
