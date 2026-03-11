$(function(){
	$("#publishBtn").click(publish);
});

function publish() {
	$("#publishModal").modal("hide");

	// 发送AJAX请求之前，将CSRF令牌设置到请求的消息头中。
//	var token = $("meta[name='_csrf']").attr("content");
//	var header = $("meta[name='_csrf_header']").attr("content");
//	$(document).ajaxSend(function(e, xhr, options){
//	    xhr.setRequestHeader(header, token);
//	});

	// 获取标题和内容
	var title = $("#recipient-name").val();
	var content = $("#message-text").val();
	// 发送异步请求（POST）
	$.post(
	    CONTEXT_PATH + "/discuss/add",
	    {"title":title,"content":content}, // 随POST请求一起发送的数据内容
	    function(data) { // 回调函数处理服务器的返回信息
	        data = $.parseJSON(data);
	        // 在显示框中显示返回信息
	        $("#hintBody").text(data.msg);
	        // 显示提示框
	        $("#hintModal").modal("show");
	        // 2秒后，自动隐藏提示框
            setTimeout(function(){
            	$("#hintModal").modal("hide");
            	// 刷新页面
            	if (data.code == 0) {
            	    window.location.reload();
            	}
            }, 2000);
	    }
	);
}