package kr.ac.knue.cms.common.domain;

import java.util.List;

public record PageResult<T>(List<T> content, int page, int size, long totalElements) {
}
