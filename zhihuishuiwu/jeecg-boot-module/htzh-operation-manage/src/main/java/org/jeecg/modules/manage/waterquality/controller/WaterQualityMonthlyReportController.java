package org.jeecg.modules.manage.waterquality.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.io.IOException;
import java.io.OutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.CommonUtils;
import org.jeecg.common.util.MinioUtil;
import org.jeecg.common.util.oss.OssBootUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import java.io.File;
import java.io.FileInputStream;
import java.io.BufferedInputStream;
import org.jeecg.modules.manage.waterquality.entity.WaterQualityMonthlyReport;
import org.jeecg.modules.manage.waterquality.service.IWaterQualityMonthlyReportService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

/**
 * @Description: 水质月报检测
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Tag(name="水质月报检测")
@RestController
@RequestMapping("/waterquality/monthlyReport")
@Slf4j
public class WaterQualityMonthlyReportController extends JeecgController<WaterQualityMonthlyReport, IWaterQualityMonthlyReportService> {
	@Autowired
	private IWaterQualityMonthlyReportService monthlyReportService;
	
	@Value("${jeecg.path.upload:}")
	private String uploadPath;
	
	@Value("${jeecg.uploadType:local}")
	private String uploadType;
	
	/**
	 * 分页列表查询
	 *
	 * @param monthlyReport
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@Operation(summary="水质月报检测-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<WaterQualityMonthlyReport>> queryPageList(WaterQualityMonthlyReport monthlyReport,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<WaterQualityMonthlyReport> queryWrapper = QueryGenerator.initQueryWrapper(monthlyReport, req.getParameterMap());
		Page<WaterQualityMonthlyReport> page = new Page<WaterQualityMonthlyReport>(pageNo, pageSize);
		IPage<WaterQualityMonthlyReport> pageList = monthlyReportService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param monthlyReport
	 * @return
	 */
	@AutoLog(value = "水质月报检测-添加")
	@Operation(summary="水质月报检测-添加")
	@RequiresPermissions("waterquality:monthly_report:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody WaterQualityMonthlyReport monthlyReport, HttpServletRequest req) {
		if (oConvertUtils.isEmpty(monthlyReport.getFilePath())) {
			return Result.error("请先上传月报文件");
		}
		
		// 如果前端没有传文件名，从文件路径中提取
		if (oConvertUtils.isEmpty(monthlyReport.getFileName()) && oConvertUtils.isNotEmpty(monthlyReport.getFilePath())) {
			String filePath = monthlyReport.getFilePath();
			// 从文件路径中提取文件名
			if (filePath.contains("/")) {
				String fileName = filePath.substring(filePath.lastIndexOf("/") + 1);
				monthlyReport.setFileName(fileName);
			} else {
				monthlyReport.setFileName(filePath);
			}
			
			// 提取文件类型
			if (monthlyReport.getFileName().contains(".")) {
				String fileType = monthlyReport.getFileName().substring(monthlyReport.getFileName().lastIndexOf(".") + 1);
				monthlyReport.setFileType(fileType);
			}
		}
		
		// 设置创建时间和创建人
		monthlyReport.setCreateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		monthlyReport.setCreateBy(username);
		
		monthlyReportService.save(monthlyReport);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param monthlyReport
	 * @return
	 */
	@AutoLog(value = "水质月报检测-编辑")
	@Operation(summary="水质月报检测-编辑")
	@RequiresPermissions("waterquality:monthly_report:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody WaterQualityMonthlyReport monthlyReport, HttpServletRequest req) {
		// 如果更新了文件路径，需要更新文件名和文件类型
		if (oConvertUtils.isNotEmpty(monthlyReport.getFilePath())) {
			String filePath = monthlyReport.getFilePath();
			// 从文件路径中提取文件名
			if (filePath.contains("/")) {
				String fileName = filePath.substring(filePath.lastIndexOf("/") + 1);
				monthlyReport.setFileName(fileName);
			} else {
				monthlyReport.setFileName(filePath);
			}
			
			// 提取文件类型
			if (monthlyReport.getFileName().contains(".")) {
				String fileType = monthlyReport.getFileName().substring(monthlyReport.getFileName().lastIndexOf(".") + 1);
				monthlyReport.setFileType(fileType);
			}
		}
		
		// 设置更新时间和更新人
		monthlyReport.setUpdateTime(new Date());
		String username = JwtUtil.getUserNameByToken(req);
		monthlyReport.setUpdateBy(username);
		
		monthlyReportService.updateById(monthlyReport);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "水质月报检测-通过id删除")
	@Operation(summary="水质月报检测-通过id删除")
	@RequiresPermissions("waterquality:monthly_report:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		// 删除文件
		WaterQualityMonthlyReport report = monthlyReportService.getById(id);
		if (report != null && oConvertUtils.isNotEmpty(report.getFilePath())) {
			deleteFile(report.getFilePath());
		}
		
		monthlyReportService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "水质月报检测-批量删除")
	@Operation(summary="水质月报检测-批量删除")
	@RequiresPermissions("waterquality:monthly_report:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		// 删除文件
		java.util.List<WaterQualityMonthlyReport> reports = monthlyReportService.listByIds(Arrays.asList(ids.split(",")));
		for (WaterQualityMonthlyReport report : reports) {
			if (report != null && oConvertUtils.isNotEmpty(report.getFilePath())) {
				deleteFile(report.getFilePath());
			}
		}
		
		this.monthlyReportService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@Operation(summary="水质月报检测-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<WaterQualityMonthlyReport> queryById(@RequestParam(name="id",required=true) String id) {
		WaterQualityMonthlyReport monthlyReport = monthlyReportService.getById(id);
		if(monthlyReport==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(monthlyReport);
	}

	/**
	 * 月报文件上传
	 *
	 * @param request
	 * @return
	 */
	@AutoLog(value = "水质月报检测-文件上传")
	@Operation(summary="水质月报检测-文件上传")
	@RequiresPermissions("waterquality:monthly_report:upload")
	@PostMapping(value = "/upload")
	public Result<Map<String, Object>> upload(HttpServletRequest request) {
		Result<Map<String, Object>> result = new Result<>();
		Map<String, Object> data = new HashMap<>();
		
		try {
			String bizPath = "waterquality/monthly";
			MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
			MultipartFile file = multipartRequest.getFile("file");
			String reportMonth = multipartRequest.getParameter("reportMonth");
			String stationName = multipartRequest.getParameter("stationName");
			
			if (file == null || file.isEmpty()) {
				return Result.error("请选择要上传的文件");
			}
			
			if (oConvertUtils.isEmpty(reportMonth)) {
				return Result.error("月份不能为空");
			}
			
			if (oConvertUtils.isEmpty(stationName)) {
				return Result.error("厂站名称不能为空");
			}
			
			// 使用框架统一上传方法
			String fileUrl = CommonUtils.upload(file, bizPath, uploadType);
			if (oConvertUtils.isEmpty(fileUrl)) {
				return Result.error("上传失败,请检查配置信息是否正确!");
			}
			
			// 保存文件信息
			WaterQualityMonthlyReport monthlyReport = new WaterQualityMonthlyReport();
			monthlyReport.setReportMonth(reportMonth);
			monthlyReport.setStationName(stationName);
			monthlyReport.setFilePath(fileUrl);
			monthlyReport.setFileName(file.getOriginalFilename());
			monthlyReport.setFileSize(file.getSize());
			
			// 获取文件类型
			String originalFilename = file.getOriginalFilename();
			if (originalFilename != null && originalFilename.contains(".")) {
				String fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
				monthlyReport.setFileType(fileType);
			}
			
			// 设置创建时间和创建人
			monthlyReport.setCreateTime(new Date());
			String username = JwtUtil.getUserNameByToken(request);
			monthlyReport.setCreateBy(username);
			
			monthlyReportService.save(monthlyReport);
			
			data.put("id", monthlyReport.getId());
			data.put("fileUrl", fileUrl);
			data.put("fileName", originalFilename);
			data.put("fileSize", file.getSize());
			
			result.setResult(data);
			result.setSuccess(true);
			result.setMessage("上传成功");
			
		} catch (Exception e) {
			log.error("文件上传失败", e);
			result.setSuccess(false);
			result.setMessage("上传失败：" + e.getMessage());
		}
		
		return result;
	}
	
	/**
	 * 下载月报文件
	 *
	 * @param id
	 * @param response
	 */
	@AutoLog(value = "水质月报检测-下载文件")
	@Operation(summary="水质月报检测-下载文件")
	@GetMapping(value = "/download")
	public void download(@RequestParam(name="id",required=true) String id, 
	                    HttpServletResponse response) {
		try {
			WaterQualityMonthlyReport monthlyReport = monthlyReportService.getById(id);
			if (monthlyReport == null) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的月报信息");
				return;
			}
			
			String filePath = monthlyReport.getFilePath();
			if (oConvertUtils.isEmpty(filePath)) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "文件路径为空");
				return;
			}
			
			// 根据存储类型获取文件流
			java.io.InputStream inputStream = null;
			if (CommonConstant.UPLOAD_TYPE_LOCAL.equals(uploadType)) {
				// 本地文件
				String localPath = uploadPath;
				if (oConvertUtils.isEmpty(localPath)) {
					response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "上传路径配置为空");
					return;
				}
				File file = new File(localPath + File.separator + filePath);
				if (!file.exists()) {
					response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
					return;
				}
				inputStream = new BufferedInputStream(new FileInputStream(file));
			} else if (CommonConstant.UPLOAD_TYPE_MINIO.equals(uploadType)) {
				// MinIO文件
				String bucketName = MinioUtil.getBucketName();
				String objectName = filePath;
				// 从完整URL中提取objectName
				if (filePath.contains(bucketName + "/")) {
					objectName = filePath.substring(filePath.indexOf(bucketName + "/") + bucketName.length() + 1);
				} else if (filePath.startsWith("http")) {
					String minioUrl = MinioUtil.getMinioUrl();
					if (filePath.startsWith(minioUrl)) {
						objectName = filePath.substring(minioUrl.length() + bucketName.length() + 1);
					}
				}
				inputStream = MinioUtil.getMinioFile(bucketName, objectName);
				if (inputStream == null) {
					response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
					return;
				}
			} else if (CommonConstant.UPLOAD_TYPE_OSS.equals(uploadType)) {
				// OSS文件
				String bucketName = OssBootUtil.getBucketName();
				String objectName = filePath;
				// 从完整URL中提取objectName
				if (filePath.startsWith("http")) {
					String staticDomain = OssBootUtil.getStaticDomain();
					if (oConvertUtils.isNotEmpty(staticDomain) && filePath.startsWith(staticDomain)) {
						objectName = filePath.substring(staticDomain.length() + 1);
					} else {
						String bucketUrl = "https://" + bucketName + "." + OssBootUtil.getEndPoint() + "/";
						if (filePath.startsWith(bucketUrl)) {
							objectName = filePath.substring(bucketUrl.length());
						}
					}
				}
				inputStream = OssBootUtil.getOssFile(objectName, bucketName);
				if (inputStream == null) {
					response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
					return;
				}
			} else {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "不支持的存储类型");
				return;
			}
			
			// 设置响应头
			String fileName = monthlyReport.getFileName();
			if (oConvertUtils.isEmpty(fileName)) {
				fileName = "monthly_report";
			}
			response.setContentType("application/octet-stream");
			response.setHeader("Content-Disposition", "attachment; filename=\"" + 
				new String(fileName.getBytes("UTF-8"), "ISO-8859-1") + "\"");
			
			// 输出文件流
			OutputStream outputStream = response.getOutputStream();
			byte[] buffer = new byte[1024];
			int len;
			while ((len = inputStream.read(buffer)) != -1) {
				outputStream.write(buffer, 0, len);
			}
			outputStream.flush();
			outputStream.close();
			inputStream.close();
			
		} catch (IOException e) {
			log.error("下载文件失败", e);
			try {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "下载文件失败");
			} catch (IOException ex) {
				log.error("发送错误响应失败", ex);
			}
		} catch (Exception e) {
			log.error("下载文件异常", e);
			try {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "下载文件异常");
			} catch (IOException ex) {
				log.error("发送错误响应失败", ex);
			}
		}
	}
	
	/**
	 * 删除文件
	 * @param filePath 文件路径
	 */
	private void deleteFile(String filePath) {
		try {
			if (CommonConstant.UPLOAD_TYPE_LOCAL.equals(uploadType)) {
				// 本地文件删除
				if (oConvertUtils.isNotEmpty(uploadPath)) {
					File file = new File(uploadPath + File.separator + filePath);
					if (file.exists()) {
						file.delete();
					}
				}
			} else if (CommonConstant.UPLOAD_TYPE_MINIO.equals(uploadType)) {
				// MinIO文件删除
				String bucketName = MinioUtil.getBucketName();
				String objectName = filePath;
				if (filePath.contains(bucketName + "/")) {
					objectName = filePath.substring(filePath.indexOf(bucketName + "/") + bucketName.length() + 1);
				}
				MinioUtil.removeObject(bucketName, objectName);
			} else if (CommonConstant.UPLOAD_TYPE_OSS.equals(uploadType)) {
				// OSS文件删除
				if (filePath.startsWith("http")) {
					OssBootUtil.deleteUrl(filePath);
				} else {
					OssBootUtil.delete(filePath);
				}
			}
		} catch (Exception e) {
			log.error("删除文件失败", e);
		}
	}
}
