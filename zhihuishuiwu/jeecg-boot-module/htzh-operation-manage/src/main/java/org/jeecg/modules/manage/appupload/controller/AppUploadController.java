package org.jeecg.modules.manage.appupload.controller;

import java.util.Arrays;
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
import org.springframework.beans.factory.annotation.Value;
import java.io.File;
import java.io.FileInputStream;
import java.io.BufferedInputStream;
import org.jeecg.modules.manage.appupload.entity.AppUpload;
import org.jeecg.modules.manage.appupload.service.IAppUploadService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.Hashtable;

/**
 * @Description: APP上传管理
 * @Author: jeecg-boot
 * @Date:   2025-01-XX
 * @Version: V1.0
 */
@Tag(name="APP上传管理")
@RestController
@RequestMapping("/appupload/appUpload")
@Slf4j
public class AppUploadController extends JeecgController<AppUpload, IAppUploadService> {
	@Autowired
	private IAppUploadService appUploadService;
	
	@Value("${jeecg.path.upload:}")
	private String uploadPath;
	
	@Value("${server.servlet.context-path:}")
	private String contextPath;
	
	@Value("${jeecg.uploadType:local}")
	private String uploadType;
	
	@Value("${jeecg.domainUrl.download:}")
	private String domainUrlPc;


	
	/**
	 * 分页列表查询
	 *
	 * @param appUpload
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@Operation(summary="APP上传管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<AppUpload>> queryPageList(AppUpload appUpload,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        QueryWrapper<AppUpload> queryWrapper = QueryGenerator.initQueryWrapper(appUpload, req.getParameterMap());
		Page<AppUpload> page = new Page<AppUpload>(pageNo, pageSize);
		IPage<AppUpload> pageList = appUploadService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param appUpload
	 * @return
	 */
	@AutoLog(value = "APP上传管理-添加")
	@Operation(summary="APP上传管理-添加")
	@RequiresPermissions("appupload:app_upload:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody AppUpload appUpload) {
		appUploadService.save(appUpload);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param appUpload
	 * @return
	 */
	@AutoLog(value = "APP上传管理-编辑")
	@Operation(summary="APP上传管理-编辑")
	@RequiresPermissions("appupload:app_upload:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody AppUpload appUpload) {
		appUploadService.updateById(appUpload);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "APP上传管理-通过id删除")
	@Operation(summary="APP上传管理-通过id删除")
	@RequiresPermissions("appupload:app_upload:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		appUploadService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "APP上传管理-批量删除")
	@Operation(summary="APP上传管理-批量删除")
	@RequiresPermissions("appupload:app_upload:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.appUploadService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@Operation(summary="APP上传管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<AppUpload> queryById(@RequestParam(name="id",required=true) String id) {
		AppUpload appUpload = appUploadService.getById(id);
		if(appUpload==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(appUpload);
	}

	/**
	 * APK文件上传
	 *
	 * @param request
	 * @return
	 */
	@AutoLog(value = "APP上传管理-APK文件上传")
	@Operation(summary="APP上传管理-APK文件上传")
	@RequiresPermissions("appupload:app_upload:upload")
	@PostMapping(value = "/upload")
	public Result<Map<String, Object>> upload(HttpServletRequest request) {
		Result<Map<String, Object>> result = new Result<>();
		Map<String, Object> data = new HashMap<>();
		
		try {
			String bizPath = "app/apk";
			MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
			MultipartFile file = multipartRequest.getFile("file");
			
			if (file == null || file.isEmpty()) {
				return Result.error("请选择要上传的文件");
			}
			
			// 验证文件类型
			String originalFilename = file.getOriginalFilename();
			if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".apk")) {
				return Result.error("只能上传APK文件");
			}
			
			// 使用框架统一上传方法
			String fileUrl = CommonUtils.upload(file, bizPath, uploadType);
			if (oConvertUtils.isEmpty(fileUrl)) {
				return Result.error("上传失败,请检查配置信息是否正确!");
			}
			
			// 保存文件信息
			AppUpload appUpload = new AppUpload();
			appUpload.setAppName(originalFilename.substring(0, originalFilename.lastIndexOf(".")));
			appUpload.setFilePath(fileUrl);
			appUpload.setFileSize(file.getSize());
			appUpload.setEnabled(1);
			appUploadService.save(appUpload);
			
			// 构建下载URL（使用下载接口）
			String downloadUrl = contextPath + "/appupload/appUpload/download?id=" + appUpload.getId();
			
			// 更新下载URL
			appUpload.setDownloadUrl(downloadUrl);
			appUploadService.updateById(appUpload);
			
			data.put("id", appUpload.getId());
			data.put("fileUrl", fileUrl);
			data.put("downloadUrl", downloadUrl);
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
	 * 生成二维码（包含下载链接）
	 *
	 * @param id
	 * @param response
	 * @return
	 */
	@AutoLog(value = "APP上传管理-生成二维码")
	@Operation(summary="APP上传管理-生成二维码")
	@GetMapping(value = "/generateQrCode")
	public void generateQrCode(@RequestParam(name="id",required=true) String id, 
	                           HttpServletRequest request,
	                           HttpServletResponse response) {
		try {
			AppUpload appUpload = appUploadService.getById(id);
			if (appUpload == null) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的APP信息");
				return;
			}
			
			// 根据存储类型构建直接的文件访问URL
			String downloadUrl = buildFileUrl(appUpload.getFilePath(), appUpload.getId(), request);
			
			// 生成二维码
			int width = 300;
			int height = 300;
			String format = "png";
			
			Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
			hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
			hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
			hints.put(EncodeHintType.MARGIN, 1);
			
			QRCodeWriter qrCodeWriter = new QRCodeWriter();
			BitMatrix bitMatrix = qrCodeWriter.encode(downloadUrl, BarcodeFormat.QR_CODE, width, height, hints);
			
			BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
			for (int x = 0; x < width; x++) {
				for (int y = 0; y < height; y++) {
					image.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
				}
			}
			
			// 输出二维码图片
			response.setContentType("image/png");
			response.setHeader("Content-Disposition", "inline; filename=qrcode.png");
			OutputStream outputStream = response.getOutputStream();
			ImageIO.write(image, format, outputStream);
			outputStream.flush();
			outputStream.close();
			
		} catch (WriterException e) {
			log.error("生成二维码失败", e);
			try {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "生成二维码失败");
			} catch (IOException ex) {
				log.error("发送错误响应失败", ex);
			}
		} catch (IOException e) {
			log.error("输出二维码失败", e);
		} catch (Exception e) {
			log.error("生成二维码异常", e);
			try {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "生成二维码异常");
			} catch (IOException ex) {
				log.error("发送错误响应失败", ex);
			}
		}
	}
	
	/**
	 * 下载APK文件
	 *
	 * @param id
	 * @param response
	 */
	@AutoLog(value = "APP上传管理-下载APK文件")
	@Operation(summary="APP上传管理-下载APK文件")
	@GetMapping(value = "/download")
	public void download(@RequestParam(name="id",required=true) String id, 
	                    HttpServletResponse response) {
		try {
			AppUpload appUpload = appUploadService.getById(id);
			if (appUpload == null) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应的APP信息");
				return;
			}
			
			String filePath = appUpload.getFilePath();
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
					// 如果是完整URL，提取路径部分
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
			String fileName = appUpload.getAppName() + ".apk";
			if (oConvertUtils.isEmpty(fileName)) {
				fileName = "app.apk";
			}
			response.setContentType("application/vnd.android.package-archive");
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
	 * 根据存储类型构建文件访问URL（与前端JUpload组件的getFileAccessHttpUrl逻辑一致）
	 * @param filePath 文件路径
	 * @param id 记录ID（用于降级到下载接口）
	 * @param request HTTP请求
	 * @return 文件访问URL
	 */
	private String buildFileUrl(String filePath, String id, HttpServletRequest request) {
		if (oConvertUtils.isEmpty(filePath)) {
			return null;
		}
		
		// 如果已经是完整URL（http/https开头），直接返回（与前端getFileAccessHttpUrl逻辑一致）
		if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
			return filePath;
		}
		
		String fileUrl = null;
		
		if (CommonConstant.UPLOAD_TYPE_LOCAL.equals(uploadType)) {
			// 本地文件：使用框架的静态文件访问接口（与前端JUpload组件逻辑一致）
			// 前端逻辑：${domainUrl}/sys/common/static/${filePath}
			String baseUrl;
			// 优先使用配置的公网域名（确保手机可以访问），如果没有配置则从请求中获取
			if (oConvertUtils.isNotEmpty(domainUrlPc)) {
				baseUrl = domainUrlPc+"/witdomboot";
			} else {
				// 降级：从请求中获取（可能无法被手机访问）
				String scheme = request.getScheme();
				String serverName = request.getServerName();
				int serverPort = request.getServerPort();
				baseUrl = scheme + "://" + serverName;
				if (serverPort != 80 && serverPort != 443) {
					baseUrl += ":" + serverPort;
				}
				baseUrl += contextPath;
			}
			// 使用框架的静态文件访问路径（与前端getFileAccessHttpUrl一致）
			fileUrl = baseUrl + "/sys/common/static/" + filePath;
		} else if (CommonConstant.UPLOAD_TYPE_MINIO.equals(uploadType)) {
			// MinIO文件：使用预签名URL（7天有效期）
			try {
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
				// 生成7天有效期的预签名URL
				fileUrl = MinioUtil.getObjectUrl(bucketName, objectName, 7 * 24 * 60 * 60);
				if (oConvertUtils.isEmpty(fileUrl)) {
					// 如果预签名URL生成失败，使用直接URL
					String minioUrl = MinioUtil.getMinioUrl();
					fileUrl = minioUrl + bucketName + "/" + objectName;
				}
			} catch (Exception e) {
				log.error("生成MinIO文件URL失败", e);
				// 降级使用直接URL
				String minioUrl = MinioUtil.getMinioUrl();
				String bucketName = MinioUtil.getBucketName();
				fileUrl = minioUrl + bucketName + "/" + filePath;
			}
		} else if (CommonConstant.UPLOAD_TYPE_OSS.equals(uploadType)) {
			// OSS文件：使用预签名URL（7天有效期）
			try {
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
				// 生成7天有效期的预签名URL
				java.util.Date expires = new java.util.Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L);
				fileUrl = OssBootUtil.getObjectUrl(bucketName, objectName, expires);
				if (oConvertUtils.isEmpty(fileUrl)) {
					// 如果预签名URL生成失败，使用直接URL
					String staticDomain = OssBootUtil.getStaticDomain();
					if (oConvertUtils.isNotEmpty(staticDomain)) {
						fileUrl = staticDomain + "/" + objectName;
					} else {
						fileUrl = "https://" + bucketName + "." + OssBootUtil.getEndPoint() + "/" + objectName;
					}
				}
			} catch (Exception e) {
				log.error("生成OSS文件URL失败", e);
				// 降级使用直接URL
				String staticDomain = OssBootUtil.getStaticDomain();
				if (oConvertUtils.isNotEmpty(staticDomain)) {
					fileUrl = staticDomain + "/" + filePath;
				} else {
					String bucketName = OssBootUtil.getBucketName();
					fileUrl = "https://" + bucketName + "." + OssBootUtil.getEndPoint() + "/" + filePath;
				}
			}
		} else {
			// 未知存储类型，使用下载接口
			String scheme = request.getScheme();
			String serverName = request.getServerName();
			int serverPort = request.getServerPort();
			String baseUrl = scheme + "://" + serverName;
			if (serverPort != 80 && serverPort != 443) {
				baseUrl += ":" + serverPort;
			}
			baseUrl += contextPath;
			fileUrl = baseUrl + "/appupload/appUpload/download?id=" + id;
		}
		
		return fileUrl;
	}


}

