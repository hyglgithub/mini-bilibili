
package com.bilike.common.exception;


/**
 * 通用业务错误码枚举。
 */
public enum CommonError {

	UNKOWN_ERROR("执行过程异常，请重试"),
	PARAS_ERROR("非法参数"),
	OBJECT_NULL("对象为空"),
	QUERY_NULL("查询结果为空"),
	REQUEST_NULL("请求参数为空");

	/**
	 * 错误消息内容
	 */
	private String errMessage;

	/**
	 * 获取错误提示信息。
	 *
	 * @return 错误提示信息
	 */
	public String getErrMessage() {
		return errMessage;
	}

	CommonError(String errMessage) {
		this.errMessage = errMessage;
	}
}
