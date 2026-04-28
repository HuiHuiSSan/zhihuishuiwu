package org.jeecg.modules.inspection.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.*;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionRepairWorkOrder;
import org.jeecg.modules.inspection.service.IInspectionRepairWorkOrderService;
import org.jeecg.modules.inspection.util.ExcelImageExportUtil;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.service.ITFilesService;
import org.jeecg.modules.workflow.flow.entity.StartProcessReturnDTO;
import org.jeecg.modules.workflow.flow.entity.bo.CompleteTaskBo;
import org.jeecg.modules.workflow.flow.entity.bo.StartProcessBo;
import org.jeecg.modules.workflow.flow.service.IFlwTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

/**
 * @Description: 维修工单（Excel图片导出终极修复，无重叠）
 * @Author: jeecg-boot
 * @Date:   2025-07-22
 * @Version: V2.0（图片导出修复版）
 */
@Tag(name="维修工单")
@RestController
@RequestMapping("/inspection/inspectionRepairWorkOrder")
@Slf4j
public class InspectionRepairWorkOrderController extends JeecgController<InspectionRepairWorkOrder, IInspectionRepairWorkOrderService> {
	@Autowired
	private IInspectionRepairWorkOrderService inspectionRepairWorkOrderService;

	@Autowired
	private IFlwTaskService flwTaskService;

	@Autowired
	private ITFilesService tFilesService;

	@Value("${jeecg.path.upload:}")
	private String uploadPath;

//	/**
//	 * 分页列表查询（原逻辑不变）
//	 */
//	@Operation(summary="维修工单-分页列表查询")
//	@GetMapping(value = "/list")
//	public Result<IPage<InspectionRepairWorkOrder>> queryPageList(InspectionRepairWorkOrder inspectionRepairWorkOrder,
//																  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
//																  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
//																  HttpServletRequest req) {
//		QueryWrapper<InspectionRepairWorkOrder> queryWrapper = QueryGenerator.initQueryWrapper(inspectionRepairWorkOrder, req.getParameterMap());
//		Page<InspectionRepairWorkOrder> page = new Page<>(pageNo, pageSize);
//		IPage<InspectionRepairWorkOrder> orderPage = inspectionRepairWorkOrderService.page(page, queryWrapper);
//		if (!orderPage.getRecords().isEmpty()) {
//			for (InspectionRepairWorkOrder order : orderPage.getRecords()){
//				// 查询维修前附件
//				TFiles frontQuery = new TFiles();
//				frontQuery.setPid(order.getId());
//				frontQuery.setType("wxgd_wxq");
//				order.setFrontFilesList(tFilesService.getList(frontQuery));
//				// 查询维修后附件
//				TFiles backQuery = new TFiles();
//				backQuery.setPid(order.getId());
//				backQuery.setType("wxgd_wxh");
//				order.setBackFilesList(tFilesService.getList(backQuery));
//			}
//		}
//		return Result.OK(orderPage);
//	}

	/**
	 * 分页列表查询（带序号）
	 */
	@Operation(summary="维修工单-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionRepairWorkOrder>> queryPageList(InspectionRepairWorkOrder inspectionRepairWorkOrder,
																  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
																  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
																  HttpServletRequest req) {
		QueryWrapper<InspectionRepairWorkOrder> queryWrapper = QueryGenerator.initQueryWrapper(inspectionRepairWorkOrder, req.getParameterMap());
		Page<InspectionRepairWorkOrder> page = new Page<>(pageNo, pageSize);
		IPage<InspectionRepairWorkOrder> orderPage = inspectionRepairWorkOrderService.page(page, queryWrapper);

		if (!orderPage.getRecords().isEmpty()) {
			// 计算序号：序号 = (当前页码 - 1) * 每页大小 + 当前行索引 + 1
			int startNumber = (pageNo - 1) * pageSize + 1;
			for (int i = 0; i < orderPage.getRecords().size(); i++) {
				InspectionRepairWorkOrder order = orderPage.getRecords().get(i);
				order.setSerialNumber(startNumber + i);

				// 查询维修前附件
				TFiles frontQuery = new TFiles();
				frontQuery.setPid(order.getId());
				frontQuery.setType("wxgd_wxq");
				order.setFrontFilesList(tFilesService.getList(frontQuery));

				// 查询维修后附件
				TFiles backQuery = new TFiles();
				backQuery.setPid(order.getId());
				backQuery.setType("wxgd_wxh");
				order.setBackFilesList(tFilesService.getList(backQuery));

				// 查询客服工单附件
				TFiles workOrderQuery = new TFiles();
				workOrderQuery.setPid(order.getId());
				workOrderQuery.setType("wxgd_gd");
				order.setWorkOrderList(tFilesService.getList(workOrderQuery));

				// 查询录音附件
				TFiles recordingQuery = new TFiles();
				recordingQuery.setPid(order.getId());
				recordingQuery.setType("wxgd_gdly");
				order.setRecordingList(tFilesService.getList(recordingQuery));
			}
		}
		return Result.OK(orderPage);
	}

//	/**
//	 * 导出Excel（精确图片大小版）- 确保所有图片大小一致，单元格中只显示图片
//	 */
//	@RequiresPermissions("inspection:inspection_repair_work_order:exportXls")
//	@RequestMapping(value = "/exportXls")
//	public void exportXls(HttpServletRequest request, HttpServletResponse response,
//						  InspectionRepairWorkOrder inspectionRepairWorkOrder) {
//		try {
//			// 设置响应头
//			String fileName = "维修工单_精确图片_" + System.currentTimeMillis() + ".xlsx";
//			fileName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
//			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//			response.setCharacterEncoding("utf-8");
//			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName);
//
//			// 查询所有数据
//			QueryWrapper<InspectionRepairWorkOrder> queryWrapper = QueryGenerator.initQueryWrapper(
//					inspectionRepairWorkOrder, request.getParameterMap());
//			List<InspectionRepairWorkOrder> list = inspectionRepairWorkOrderService.list(queryWrapper);
//
//			// 创建Excel工作簿
//			XSSFWorkbook workbook = new XSSFWorkbook();
//			XSSFSheet sheet = workbook.createSheet("维修工单");
//
//			// 创建样式
//			XSSFCellStyle headerStyle = ExcelImageExportUtil.createHeaderStyle(workbook);
//			XSSFCellStyle dataStyle = ExcelImageExportUtil.createDataStyle(workbook);
//			XSSFCellStyle dateStyle = createDateStyle(workbook);
//			XSSFCellStyle imageCellStyle = ExcelImageExportUtil.createImageCellStyle(workbook);
//
//			// 设置列宽（使用较小的列宽）
//			// 基本信息列（前14列）
//			int[] basicColumnWidths = {15, 10, 12, 15, 12, 10, 12, 20, 20, 8, 8, 15, 15, 15};
//			for (int i = 0; i < basicColumnWidths.length; i++) {
//				sheet.setColumnWidth(i, basicColumnWidths[i] * 256);
//			}
//
//			// 图片列（每张图片一列，各5列，共10列）
//			// 设置较小的列宽，限制图片大小
//			int imageColumnWidth = 8; // 8个字符宽度（约2cm）
//
//			// 维修前图片1-5列
//			for (int i = 14; i < 19; i++) {
//				sheet.setColumnWidth(i, imageColumnWidth * 256);
//			}
//
//			// 维修后图片1-5列
//			for (int i = 19; i < 24; i++) {
//				sheet.setColumnWidth(i, imageColumnWidth * 256);
//			}
//
//			// 其他列（维修情况和创建时间）
//			sheet.setColumnWidth(24, 25 * 256);  // 维修情况
//			sheet.setColumnWidth(25, 15 * 256);  // 创建时间
//
//			// 创建表头
//			XSSFRow headerRow = sheet.createRow(0);
//
//			// 基本信息表头
//			String[] basicHeaders = {
//					"工单编号", "工单状态", "工程类型", "所属工程", "设备名称",
//					"任务来源", "来源编号", "维修原因", "维修地址", "申请人",
//					"维修人", "计划开始时间", "实际开始时间", "实际结束时间"
//			};
//
//			// 维修前图片表头
//			String[] frontImageHeaders = {
//					"维修申请1", "维修申请2", "维修申请3", "维修申请4", "维修申请5"
//			};
//
//			// 维修后图片表头
//			String[] backImageHeaders = {
//					"维修后1", "维修后2", "维修后3", "维修后4", "维修后5"
//			};
//
//			// 其他表头
//			String[] otherHeaders = {
//					"维修情况", "创建时间"
//			};
//
//			// 设置表头
//			int colIndex = 0;
//
//			// 基本信息表头
//			for (String header : basicHeaders) {
//				XSSFCell cell = headerRow.createCell(colIndex++);
//				cell.setCellValue(header);
//				cell.setCellStyle(headerStyle);
//			}
//
//			// 维修前图片表头
//			for (String header : frontImageHeaders) {
//				XSSFCell cell = headerRow.createCell(colIndex++);
//				cell.setCellValue(header);
//				cell.setCellStyle(headerStyle);
//			}
//
//			// 维修后图片表头
//			for (String header : backImageHeaders) {
//				XSSFCell cell = headerRow.createCell(colIndex++);
//				cell.setCellValue(header);
//				cell.setCellStyle(headerStyle);
//			}
//
//			// 其他表头
//			for (String header : otherHeaders) {
//				XSSFCell cell = headerRow.createCell(colIndex++);
//				cell.setCellValue(header);
//				cell.setCellStyle(headerStyle);
//			}
//
//			// 填充数据
//			int rowNum = 1;
//			for (InspectionRepairWorkOrder order : list) {
//				XSSFRow row = sheet.createRow(rowNum);
//
//				// 设置较小的行高，强制限制图片大小
//				row.setHeight((short) 800);  // 40点高度
//
//				// 设置基本信息
//				setBasicInfoToRow(row, order, dataStyle, workbook, dateStyle);
//
//				// 查询附件
//				List<TFiles> frontFiles = getFilesByType(order.getId(), "wxgd_wxq");
//				List<TFiles> backFiles = getFilesByType(order.getId(), "wxgd_wxh");
//
//				// 设置维修前图片（每张图片一个单元格）
//				int frontColStart = 14;  // 维修前图片1从第14列开始
//				for (int i = 0; i < 5; i++) {
//					int colNum = frontColStart + i;
//					XSSFCell cell = row.createCell(colNum);
//
//					if (i < frontFiles.size()) {
//						// 有图片，插入图片
//						TFiles file = frontFiles.get(i);
//						cell.setCellStyle(imageCellStyle);
//
//						// 重要：这里不设置任何文本内容，只插入图片
//						// 使用精确大小的图片插入方法
//						ExcelImageExportUtil.insertSimpleFixedImage(workbook, sheet, rowNum, colNum, file);
//					} else {
//						// 无图片，留空
//						cell.setCellValue("");
//						cell.setCellStyle(dataStyle);
//					}
//				}
//
//				// 设置维修后图片（每张图片一个单元格）
//				int backColStart = 19;  // 维修后图片1从第19列开始
//				for (int i = 0; i < 5; i++) {
//					int colNum = backColStart + i;
//					XSSFCell cell = row.createCell(colNum);
//
//					if (i < backFiles.size()) {
//						// 有图片，插入图片
//						TFiles file = backFiles.get(i);
//						cell.setCellStyle(imageCellStyle);
//
//						// 重要：这里不设置任何文本内容，只插入图片
//						// 使用精确大小的图片插入方法
//						ExcelImageExportUtil.insertSimpleFixedImage(workbook, sheet, rowNum, colNum, file);
//					} else {
//						// 无图片，留空
//						cell.setCellValue("");
//						cell.setCellStyle(dataStyle);
//					}
//				}
//
//				// 设置维修情况和创建时间
//				ExcelImageExportUtil.setCellValue(row, 24, order.getRepairSituation(), dataStyle);
//				setDateCellValue(row, 25, order.getCreateTime(), workbook, dateStyle);
//
//				rowNum++;
//			}
//
//			// 写入响应流
//			workbook.write(response.getOutputStream());
//			workbook.close();
//
//		} catch (Exception e) {
//			log.error("导出维修工单失败", e);
//			try {
//				response.reset();
//				response.setContentType("application/json");
//				response.setCharacterEncoding("utf-8");
//				response.getWriter().println("{\"success\":false,\"message\":\"导出失败：" + e.getMessage() + "\"}");
//			} catch (IOException ex) {
//				log.error("导出失败后返回错误信息失败", ex);
//			}
//		}
//	}

	/**
	 * 导出Excel（带序号）- 确保所有图片大小一致，单元格中只显示图片
	 */
	@RequiresPermissions("inspection:inspection_repair_work_order:exportXls")
	@RequestMapping(value = "/exportXls")
	public void exportXls(HttpServletRequest request, HttpServletResponse response,
						  InspectionRepairWorkOrder inspectionRepairWorkOrder) {
		try {
			// 设置响应头
			String fileName = "维修工单_精确图片_" + System.currentTimeMillis() + ".xlsx";
			fileName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName);

			// 查询所有数据
			QueryWrapper<InspectionRepairWorkOrder> queryWrapper = QueryGenerator.initQueryWrapper(
					inspectionRepairWorkOrder, request.getParameterMap());
			List<InspectionRepairWorkOrder> list = inspectionRepairWorkOrderService.list(queryWrapper);

			// 创建Excel工作簿
			XSSFWorkbook workbook = new XSSFWorkbook();
			XSSFSheet sheet = workbook.createSheet("维修工单");

			// 创建样式
			XSSFCellStyle headerStyle = ExcelImageExportUtil.createHeaderStyle(workbook);
			XSSFCellStyle dataStyle = ExcelImageExportUtil.createDataStyle(workbook);
			XSSFCellStyle dateStyle = createDateStyle(workbook);
			XSSFCellStyle imageCellStyle = ExcelImageExportUtil.createImageCellStyle(workbook);

			// 设置列宽（序号列设为8个字符宽度）
			// 注意：现在有15个基础列 + 10个图片列 + 2个其他列 = 27列，但序号是新增的，所以需要调整
			// 基本信息列（前15列，包含新增的序号列）
			int[] basicColumnWidths = {8, 15, 10, 12, 15, 12, 10, 12, 20, 20, 8, 8, 15, 15, 15};
			for (int i = 0; i < basicColumnWidths.length; i++) {
				sheet.setColumnWidth(i, basicColumnWidths[i] * 256);
			}

			// 图片列（每张图片一列，各5列，共10列）
			// 设置较小的列宽，限制图片大小
			int imageColumnWidth = 8; // 8个字符宽度（约2cm）

			// 维修前图片1-5列（从第15列开始）
			for (int i = 15; i < 20; i++) {
				sheet.setColumnWidth(i, imageColumnWidth * 256);
			}

			// 维修后图片1-5列（从第20列开始）
			for (int i = 20; i < 25; i++) {
				sheet.setColumnWidth(i, imageColumnWidth * 256);
			}

			// 其他列（维修情况和创建时间）
			sheet.setColumnWidth(25, 25 * 256);  // 维修情况
			sheet.setColumnWidth(26, 15 * 256);  // 创建时间

			// 创建表头
			XSSFRow headerRow = sheet.createRow(0);

			// 新增序号表头
			List<String> headers = new ArrayList<>();
			headers.add("序号");

			// 基本信息表头
			headers.addAll(Arrays.asList(
					"工单编号", "工单状态", "工程类型", "所属工程", "设备名称",
					"任务来源", "来源编号", "维修原因", "维修地址", "申请人",
					"维修人", "计划开始时间", "实际开始时间", "实际结束时间"
			));

			// 维修前图片表头
			headers.addAll(Arrays.asList(
					"维修申请1", "维修申请2", "维修申请3", "维修申请4", "维修申请5"
			));

			// 维修后图片表头
			headers.addAll(Arrays.asList(
					"维修后1", "维修后2", "维修后3", "维修后4", "维修后5"
			));

			// 其他表头
			headers.addAll(Arrays.asList(
					"维修情况", "创建时间"
			));

			// 设置表头
			for (int i = 0; i < headers.size(); i++) {
				XSSFCell cell = headerRow.createCell(i);
				cell.setCellValue(headers.get(i));
				cell.setCellStyle(headerStyle);
			}

			// 填充数据（带序号）
			int rowNum = 1;
			for (int i = 0; i < list.size(); i++) {
				InspectionRepairWorkOrder order = list.get(i);
				XSSFRow row = sheet.createRow(rowNum);

				// 设置行号
				order.setSerialNumber(i + 1);

				// 设置较小的行高，强制限制图片大小
				row.setHeight((short) 800);  // 40点高度

				// 设置序号（第一列）
				XSSFCell serialCell = row.createCell(0);
				serialCell.setCellValue(order.getSerialNumber());
				serialCell.setCellStyle(dataStyle);

				// 设置基本信息（从第二列开始）
				setBasicInfoToRow(row, order, dataStyle, workbook, dateStyle);

				// 查询附件
				List<TFiles> frontFiles = getFilesByType(order.getId(), "wxgd_wxq");
				List<TFiles> backFiles = getFilesByType(order.getId(), "wxgd_wxh");

				// 设置维修前图片（从第16列开始，因为序号占用了第1列）
				int frontColStart = 15;  // 维修前图片1从第15列开始（0-based索引）
				for (int j = 0; j < 5; j++) {
					int colNum = frontColStart + j;
					XSSFCell cell = row.createCell(colNum);

					if (j < frontFiles.size()) {
						// 有图片，插入图片
						TFiles file = frontFiles.get(j);
						cell.setCellStyle(imageCellStyle);

						// 使用精确大小的图片插入方法
						ExcelImageExportUtil.insertSimpleFixedImage(workbook, sheet, rowNum, colNum, file);
					} else {
						// 无图片，留空
						cell.setCellValue("");
						cell.setCellStyle(dataStyle);
					}
				}

				// 设置维修后图片（从第20列开始）
				int backColStart = 20;  // 维修后图片1从第20列开始
				for (int j = 0; j < 5; j++) {
					int colNum = backColStart + j;
					XSSFCell cell = row.createCell(colNum);

					if (j < backFiles.size()) {
						// 有图片，插入图片
						TFiles file = backFiles.get(j);
						cell.setCellStyle(imageCellStyle);

						// 使用精确大小的图片插入方法
						ExcelImageExportUtil.insertSimpleFixedImage(workbook, sheet, rowNum, colNum, file);
					} else {
						// 无图片，留空
						cell.setCellValue("");
						cell.setCellStyle(dataStyle);
					}
				}

				// 设置维修情况和创建时间
				ExcelImageExportUtil.setCellValue(row, 25, order.getRepairSituation(), dataStyle);
				setDateCellValue(row, 26, order.getCreateTime(), workbook, dateStyle);

				rowNum++;
			}

			// 写入响应流
			workbook.write(response.getOutputStream());
			workbook.close();

		} catch (Exception e) {
			log.error("导出维修工单失败", e);
			try {
				response.reset();
				response.setContentType("application/json");
				response.setCharacterEncoding("utf-8");
				response.getWriter().println("{\"success\":false,\"message\":\"导出失败：" + e.getMessage() + "\"}");
			} catch (IOException ex) {
				log.error("导出失败后返回错误信息失败", ex);
			}
		}
	}

//	/**
//	 * 设置基本信息到行
//	 */
//	private void setBasicInfoToRow(XSSFRow row, InspectionRepairWorkOrder order,
//								   XSSFCellStyle dataStyle, XSSFWorkbook workbook,
//								   XSSFCellStyle dateStyle) {
//		// 工单基本信息
//		ExcelImageExportUtil.setCellValue(row, 0, order.getWorkOrderCode(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 1, convertWorkOrderState(order.getWorkOrderState()), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 2, order.getProjectTypeName(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 3, order.getProjectName(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 4, order.getDeviceName(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 5, order.getTaskSource(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 6, order.getSourceCode(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 7, order.getRepairReason(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 8, order.getRepairAddress(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 9, order.getApplyBy(), dataStyle);
//		ExcelImageExportUtil.setCellValue(row, 10, order.getRepairBy(), dataStyle);
//
//		// 日期字段
//		setDateCellValue(row, 11, order.getPlanBeginTime(), workbook, dateStyle);
//		setDateCellValue(row, 12, order.getActualBeginTime(), workbook, dateStyle);
//		setDateCellValue(row, 13, order.getActualEndTime(), workbook, dateStyle);
//	}

	/**
	 * 设置基本信息到行（调整列索引，因为新增了序号列）
	 */
	private void setBasicInfoToRow(XSSFRow row, InspectionRepairWorkOrder order,
								   XSSFCellStyle dataStyle, XSSFWorkbook workbook,
								   XSSFCellStyle dateStyle) {
		// 注意：由于第一列是序号（0），所以基本信息从第1列开始

		// 工单基本信息（索引从1开始）
		ExcelImageExportUtil.setCellValue(row, 1, order.getWorkOrderCode(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 2, convertWorkOrderState(order.getWorkOrderState()), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 3, order.getProjectTypeName(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 4, order.getProjectName(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 5, order.getDeviceName(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 6, order.getTaskSource(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 7, order.getSourceCode(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 8, order.getRepairReason(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 9, order.getRepairAddress(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 10, order.getApplyBy(), dataStyle);
		ExcelImageExportUtil.setCellValue(row, 11, order.getRepairBy(), dataStyle);

		// 日期字段（索引+1）
		setDateCellValue(row, 12, order.getPlanBeginTime(), workbook, dateStyle);
		setDateCellValue(row, 13, order.getActualBeginTime(), workbook, dateStyle);
		setDateCellValue(row, 14, order.getActualEndTime(), workbook, dateStyle);
	}

	/**
	 * 创建日期样式
	 */
	private XSSFCellStyle createDateStyle(XSSFWorkbook workbook) {
		XSSFCellStyle style = workbook.createCellStyle();
		style.setAlignment(HorizontalAlignment.CENTER);
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		style.setBorderBottom(BorderStyle.THIN);
		style.setBorderTop(BorderStyle.THIN);
		style.setBorderRight(BorderStyle.THIN);
		style.setBorderLeft(BorderStyle.THIN);
		style.setWrapText(true);

		XSSFDataFormat format = workbook.createDataFormat();
		style.setDataFormat(format.getFormat("yyyy-mm-dd hh:mm:ss"));
		return style;
	}

	/**
	 * 设置日期单元格值
	 */
	private void setDateCellValue(XSSFRow row, int colNum, Date date, XSSFWorkbook workbook, XSSFCellStyle dateStyle) {
		XSSFCell cell = row.createCell(colNum);

		if (date == null) {
			cell.setCellValue("");
			cell.setCellStyle(dateStyle);
			return;
		}

		cell.setCellStyle(dateStyle);
		cell.setCellValue(date);
	}

	/**
	 * 根据类型获取文件列表
	 */
	private List<TFiles> getFilesByType(String pid, String type) {
		try {
			TFiles query = new TFiles();
			query.setPid(pid);
			query.setType(type);
			List<TFiles> files = tFilesService.getList(query);
			return files != null ? files : new ArrayList<>();
		} catch (Exception e) {
			log.error("查询附件失败", e);
			return new ArrayList<>();
		}
	}

	/**
	 * 转换工单状态
	 */
	private String convertWorkOrderState(String state) {
		if (state == null) return "";
		switch (state) {
			case "0": return "待维修";
			case "1": return "维修中";
			case "2": return "已完成";
			default: return state;
		}
	}

	/**
	 * 添加（原逻辑不变）
	 */
	@AutoLog(value = "维修工单-添加")
	@Operation(summary="维修工单-添加")
	@RequiresPermissions("inspection:inspection_repair_work_order:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionRepairWorkOrder inspectionRepairWorkOrder) {
		inspectionRepairWorkOrderService.save(inspectionRepairWorkOrder);
		return Result.OK("添加成功！");
	}

	/**
	 * 编辑（原逻辑不变）
	 */
	@AutoLog(value = "维修工单-编辑")
	@Operation(summary="维修工单-编辑")
	@RequiresPermissions("inspection:inspection_repair_work_order:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionRepairWorkOrder inspectionRepairWorkOrder) {
		inspectionRepairWorkOrderService.updateById(inspectionRepairWorkOrder);
		return Result.OK("编辑成功!");
	}

	/**
	 * 结束维修（原逻辑不变）
	 */
	@AutoLog(value = "维修工单-结束维修")
	@Operation(summary="维修工单-结束维修")
	@RequiresPermissions("inspection:inspection_repair_work_order:endRepair")
	@RequestMapping(value = "/endRepair", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> endRepair(@RequestBody InspectionRepairWorkOrder inspectionRepairWorkOrder) {
		StartProcessBo bo =new StartProcessBo();
		bo.setBusinessId(inspectionRepairWorkOrder.getId());
		bo.setFlowCode("leave1");
		final StartProcessReturnDTO returnDTO = flwTaskService.startWorkFlow(bo);
		Long taskId = returnDTO.getTaskId();
		CompleteTaskBo completeTaskBo = new CompleteTaskBo();
		completeTaskBo.setTaskId(taskId);
		flwTaskService.completeTask(completeTaskBo);
		inspectionRepairWorkOrderService.endRepair(inspectionRepairWorkOrder);
		return Result.OK("结束维修成功!");
	}

	/**
	 * 提交验收（原逻辑不变）
	 */
	@AutoLog(value = "维修工单-提交验收")
	@Operation(summary="维修工单-提交验收")
	@RequiresPermissions("inspection:inspection_repair_work_order:submitCheck")
	@RequestMapping(value = "/submitCheck", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> submitCheck(@RequestBody InspectionRepairWorkOrder inspectionRepairWorkOrder) {
		inspectionRepairWorkOrder.setWorkOrderState("2");
		inspectionRepairWorkOrderService.updateById(inspectionRepairWorkOrder);
		inspectionRepairWorkOrderService.submitCheck(inspectionRepairWorkOrder);

		// 新增附件----维修前
		if(inspectionRepairWorkOrder.getFrontFilesList() != null && !inspectionRepairWorkOrder.getFrontFilesList().isEmpty()) {
			QueryWrapper<TFiles> deleteFrontQuery = new QueryWrapper<>();
			deleteFrontQuery.eq("pid", inspectionRepairWorkOrder.getId()).eq("type", "wxgd_wxq");
			tFilesService.remove(deleteFrontQuery);
			for(TFiles tFiles : inspectionRepairWorkOrder.getFrontFilesList()){
				TFiles newFile = new TFiles();
				newFile.setType("wxgd_wxq");
				newFile.setPid(inspectionRepairWorkOrder.getId());
				newFile.setFileName(tFiles.getFileName());
				newFile.setFileUrl(tFiles.getFileUrl());
				newFile.setFileExtension(tFiles.getFileExtension());
				newFile.setFileType("1");
				newFile.setOriginFileFame(tFiles.getOriginFileFame());
				tFilesService.save(newFile);
			}
		}

		// 新增附件----维修后
		if(inspectionRepairWorkOrder.getBackFilesList() != null && !inspectionRepairWorkOrder.getBackFilesList().isEmpty()) {
			QueryWrapper<TFiles> deleteBackQuery = new QueryWrapper<>();
			deleteBackQuery.eq("pid", inspectionRepairWorkOrder.getId()).eq("type", "wxgd_wxh");
			tFilesService.remove(deleteBackQuery);
			for(TFiles tFiles : inspectionRepairWorkOrder.getBackFilesList()){
				TFiles newFile = new TFiles();
				newFile.setType("wxgd_wxh");
				newFile.setPid(inspectionRepairWorkOrder.getId());
				newFile.setFileName(tFiles.getFileName());
				newFile.setFileUrl(tFiles.getFileUrl());
				newFile.setFileExtension(tFiles.getFileExtension());
				newFile.setFileType("1");
				newFile.setOriginFileFame(tFiles.getOriginFileFame());
				tFilesService.save(newFile);
			}
		}

		// 新增附件----客服工单图片
		if(inspectionRepairWorkOrder.getWorkOrderList() != null && !inspectionRepairWorkOrder.getWorkOrderList().isEmpty()) {
			QueryWrapper<TFiles> deleteBackQuery = new QueryWrapper<>();
			deleteBackQuery.eq("pid", inspectionRepairWorkOrder.getId()).eq("type", "wxgd_gd");
			tFilesService.remove(deleteBackQuery);
			for(TFiles tFiles : inspectionRepairWorkOrder.getWorkOrderList()){
				TFiles newFile = new TFiles();
				newFile.setType("wxgd_gd");
				newFile.setPid(inspectionRepairWorkOrder.getId());
				newFile.setFileName(tFiles.getFileName());
				newFile.setFileUrl(tFiles.getFileUrl());
				newFile.setFileExtension(tFiles.getFileExtension());
				newFile.setFileType("1");
				newFile.setOriginFileFame(tFiles.getOriginFileFame());
				tFilesService.save(newFile);
			}
		}

		// 新增附件----客服工单录音
		if(inspectionRepairWorkOrder.getRecordingList() != null && !inspectionRepairWorkOrder.getRecordingList().isEmpty()) {
			QueryWrapper<TFiles> deleteBackQuery = new QueryWrapper<>();
			deleteBackQuery.eq("pid", inspectionRepairWorkOrder.getId()).eq("type", "wxgd_gdly");
			tFilesService.remove(deleteBackQuery);
			for(TFiles tFiles : inspectionRepairWorkOrder.getRecordingList()){
				TFiles newFile = new TFiles();
				newFile.setType("wxgd_gdly");
				newFile.setPid(inspectionRepairWorkOrder.getId());
				newFile.setFileName(tFiles.getFileName());
				newFile.setFileUrl(tFiles.getFileUrl());
				newFile.setFileExtension(tFiles.getFileExtension());
				newFile.setFileType("0");
				newFile.setOriginFileFame(tFiles.getOriginFileFame());
				tFilesService.save(newFile);
			}
		}

		// 验收流程
		StartProcessBo bo =new StartProcessBo();
		bo.setBusinessId(inspectionRepairWorkOrder.getId());
		bo.setFlowCode("leave9");
		final StartProcessReturnDTO returnDTO = flwTaskService.startWorkFlow(bo);
		Long taskId = returnDTO.getTaskId();
		CompleteTaskBo completeTaskBo = new CompleteTaskBo();
		completeTaskBo.setTaskId(taskId);
		flwTaskService.completeTask(completeTaskBo);
		return Result.OK("提交验收成功!");
	}

	/**
	 * 通过id删除（原逻辑不变）
	 */
	@AutoLog(value = "维修工单-通过id删除")
	@Operation(summary="维修工单-通过id删除")
	@RequiresPermissions("inspection:inspection_repair_work_order:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionRepairWorkOrderService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 * 批量删除（原逻辑不变）
	 */
	@AutoLog(value = "维修工单-批量删除")
	@Operation(summary="维修工单-批量删除")
	@RequiresPermissions("inspection:inspection_repair_work_order:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionRepairWorkOrderService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询（原逻辑不变）
	 */
	@Operation(summary="维修工单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionRepairWorkOrder> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionRepairWorkOrder inspectionRepairWorkOrder = inspectionRepairWorkOrderService.getById(id);
		if(inspectionRepairWorkOrder==null) {
			return Result.error("未找到对应数据");
		}
		// 查询维修前附件
		TFiles tFiles = new TFiles();
		tFiles.setPid(inspectionRepairWorkOrder.getId());
		tFiles.setType("wxgd_wxq");
		inspectionRepairWorkOrder.setFrontFilesList(tFilesService.getList(tFiles));
		// 查询维修后附件
		TFiles tFiles1 = new TFiles();
		tFiles1.setPid(inspectionRepairWorkOrder.getId());
		tFiles1.setType("wxgd_wxh");
		inspectionRepairWorkOrder.setBackFilesList(tFilesService.getList(tFiles1));

		// 查询客服工单图片
		TFiles tFiles2 = new TFiles();
		tFiles2.setPid(inspectionRepairWorkOrder.getId());
		tFiles2.setType("wxgd_gd");
		inspectionRepairWorkOrder.setWorkOrderList(tFilesService.getList(tFiles2));
		// 查询客服工单录音
		TFiles tFiles3 = new TFiles();
		tFiles3.setPid(inspectionRepairWorkOrder.getId());
		tFiles3.setType("wxgd_gdly");
		inspectionRepairWorkOrder.setRecordingList(tFilesService.getList(tFiles3));
		return Result.OK(inspectionRepairWorkOrder);
	}

	/**
	 * 通过excel导入数据（原逻辑不变）
	 */
	@RequiresPermissions("inspection:inspection_repair_work_order:importExcel")
	@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		return super.importExcel(request, response, InspectionRepairWorkOrder.class);
	}
}