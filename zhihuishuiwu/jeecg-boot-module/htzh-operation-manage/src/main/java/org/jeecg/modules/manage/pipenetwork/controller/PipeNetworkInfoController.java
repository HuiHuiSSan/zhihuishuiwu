package org.jeecg.modules.manage.pipenetwork.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.manage.pipenetwork.entity.PipeNetworkInfo;
import org.springframework.context.ApplicationContext;
import org.jeecg.modules.manage.pipenetwork.service.IPipeNetworkInfoService;
import org.jeecg.common.system.vo.DictModel;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.config.JeecgBaseConfig;

 /**
 * @Description: pipe_network_info
 * @Author: jeecg-boot
 * @Date:   2025-07-02
 * @Version: V1.0
 */
@Tag(name="pipe_network_info")
@RestController
@RequestMapping("/pipenetwork/pipeNetworkInfo")
@Slf4j
public class PipeNetworkInfoController extends JeecgController<PipeNetworkInfo, IPipeNetworkInfoService> {
	@Autowired
	private IPipeNetworkInfoService pipeNetworkInfoService;
	@Autowired
	private JeecgBaseConfig jeecgBaseConfig;
	@Autowired
	private ApplicationContext applicationContext;
	
	/**
	 * 获取字典服务
	 */
	@SuppressWarnings("unchecked")
	private Object getSysDictService() {
		return applicationContext.getBean("sysDictServiceImpl");
	}
	
	/**
	 * 查询字典项
	 */
	@SuppressWarnings("unchecked")
	private List<DictModel> queryDictItemsByCode(String code) {
		try {
			Object dictService = getSysDictService();
			java.lang.reflect.Method method = dictService.getClass().getMethod("queryDictItemsByCode", String.class);
			return (List<DictModel>) method.invoke(dictService, code);
		} catch (Exception e) {
			log.error("查询字典项失败: " + code, e);
			return new ArrayList<>();
		}
	}
	
	// 行政区划映射（与前端保持一致）
	private static final Map<String, String> REGION_MAP = new HashMap<>();
	static {
		REGION_MAP.put("370113", "长清区");
		REGION_MAP.put("370113001", "文昌街道");
		REGION_MAP.put("370113002", "崮云湖街道");
		REGION_MAP.put("370113003", "平安街道");
		REGION_MAP.put("370113004", "五峰山街道");
		REGION_MAP.put("370113005", "归德街道");
		REGION_MAP.put("370113006", "张夏街道");
		REGION_MAP.put("370113007", "万德街道");
		REGION_MAP.put("370113008", "孝里街道");
		REGION_MAP.put("370113101", "马山镇");
		REGION_MAP.put("370113102", "双泉镇");
	}
	
	/**
	 * 分页列表查询
	 *
	 * @param pipeNetworkInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "pipe_network_info-分页列表查询")
	@Operation(summary="pipe_network_info-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<PipeNetworkInfo>> queryPageList(PipeNetworkInfo pipeNetworkInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        // 自定义查询规则
        Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
        // 自定义多选的查询规则为：LIKE_WITH_OR
        customeRuleMap.put("assetType", QueryRuleEnum.LIKE_WITH_OR);
        customeRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);
        QueryWrapper<PipeNetworkInfo> queryWrapper = QueryGenerator.initQueryWrapper(pipeNetworkInfo, req.getParameterMap(),customeRuleMap);
        // 按create_time倒序排序
        queryWrapper.orderByDesc("create_time");
		Page<PipeNetworkInfo> page = new Page<PipeNetworkInfo>(pageNo, pageSize);
		IPage<PipeNetworkInfo> pageList = pipeNetworkInfoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	 /**
	  * 不分页列表查询管网资产
	  *
	  * @param pipeNetworkInfo
	  * @param req
	  * @return
	  */
	 @Operation(summary="pipe_network_info-不分页列表查询管网资产")
	 @GetMapping(value = "/listNotPage")
	 public Result<List<PipeNetworkInfo>> listNotPage(PipeNetworkInfo pipeNetworkInfo,
														 HttpServletRequest req) {
		 // 自定义查询规则
		 Map<String, QueryRuleEnum> customeRuleMap = new HashMap<>();
		 // 自定义多选的查询规则为：LIKE_WITH_OR
		 customeRuleMap.put("assetType", QueryRuleEnum.LIKE_WITH_OR);
		 customeRuleMap.put("region", QueryRuleEnum.LIKE_WITH_OR);
		 QueryWrapper<PipeNetworkInfo> queryWrapper = QueryGenerator.initQueryWrapper(pipeNetworkInfo, req.getParameterMap(),customeRuleMap);
		 // 按create_time倒序排序
		 queryWrapper.orderByDesc("create_time");
		 List<PipeNetworkInfo> pageList = pipeNetworkInfoService.list(queryWrapper);
		 return Result.OK(pageList);
	 }
	/**
	 *   添加
	 *
	 * @param pipeNetworkInfo
	 * @return
	 */
	@AutoLog(value = "pipe_network_info-添加")
	@Operation(summary="pipe_network_info-添加")
	@RequiresPermissions("pipenetwork:pipe_network_info:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody PipeNetworkInfo pipeNetworkInfo) {
		pipeNetworkInfoService.save(pipeNetworkInfo);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param pipeNetworkInfo
	 * @return
	 */
	@AutoLog(value = "pipe_network_info-编辑")
	@Operation(summary="pipe_network_info-编辑")
	@RequiresPermissions("pipenetwork:pipe_network_info:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody PipeNetworkInfo pipeNetworkInfo) {
		pipeNetworkInfoService.updateById(pipeNetworkInfo);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "pipe_network_info-通过id删除")
	@Operation(summary="pipe_network_info-通过id删除")
	@RequiresPermissions("pipenetwork:pipe_network_info:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		pipeNetworkInfoService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "pipe_network_info-批量删除")
	@Operation(summary="pipe_network_info-批量删除")
	@RequiresPermissions("pipenetwork:pipe_network_info:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.pipeNetworkInfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "pipe_network_info-通过id查询")
	@Operation(summary="pipe_network_info-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<PipeNetworkInfo> queryById(@RequestParam(name="id",required=true) String id) {
		PipeNetworkInfo pipeNetworkInfo = pipeNetworkInfoService.getById(id);
		if(pipeNetworkInfo==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(pipeNetworkInfo);
	}

    /**
    * 导出excel（字典值转换为文本）
    *
    * @param request
    * @param pipeNetworkInfo
    */
    @RequiresPermissions("pipenetwork:pipe_network_info:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PipeNetworkInfo pipeNetworkInfo) {
        // Step.1 组装查询条件
        QueryWrapper<PipeNetworkInfo> queryWrapper = QueryGenerator.initQueryWrapper(pipeNetworkInfo, request.getParameterMap());
        
        // 过滤选中数据
        String selections = request.getParameter("selections");
        if (oConvertUtils.isNotEmpty(selections)) {
            List<String> selectionList = Arrays.asList(selections.split(","));
            queryWrapper.in("id", selectionList);
        }
        
        // Step.2 获取导出数据
        List<PipeNetworkInfo> exportList = service.list(queryWrapper);
        
        // Step.3 转换字典值为文本
        List<PipeNetworkInfo> convertedList = convertDictValues(exportList);
        
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "pipe_network_info");
        mv.addObject(NormalExcelConstants.CLASS, PipeNetworkInfo.class);
        
        LoginUser sysUser = (LoginUser) org.apache.shiro.SecurityUtils.getSubject().getPrincipal();
        ExportParams exportParams = new ExportParams("pipe_network_info报表", "导出人:" + sysUser.getRealname(), "pipe_network_info");
        exportParams.setImageBasePath(jeecgBaseConfig.getPath().getUpload());
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, convertedList);
        return mv;
    }
    
    /**
     * 转换字典值为文本
     */
    private List<PipeNetworkInfo> convertDictValues(List<PipeNetworkInfo> list) {
        // 获取资产类型字典
        List<DictModel> assetTypeDict = queryDictItemsByCode("pipe_network_type");
        Map<String, String> assetTypeMap = new HashMap<>();
        for (DictModel dict : assetTypeDict) {
            assetTypeMap.put(dict.getValue(), dict.getText());
        }
        
        // 转换数据（直接修改原对象，避免属性丢失）
        for (PipeNetworkInfo item : list) {
            // 转换资产类型
            if (oConvertUtils.isNotEmpty(item.getAssetType())) {
                String assetTypeText = assetTypeMap.get(item.getAssetType());
                if (oConvertUtils.isNotEmpty(assetTypeText)) {
                    item.setAssetType(assetTypeText);
                }
            }
            
            // 转换行政区划
            if (oConvertUtils.isNotEmpty(item.getRegion())) {
                String regionText = REGION_MAP.get(item.getRegion());
                if (oConvertUtils.isNotEmpty(regionText)) {
                    item.setRegion(regionText);
                }
            }
        }
        return list;
    }

    /**
      * 通过excel导入数据（将文本转换为字典值）
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("pipenetwork:pipe_network_info:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            // 获取上传文件对象
            MultipartFile file = entity.getValue();
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                List<PipeNetworkInfo> list = ExcelImportUtil.importExcel(file.getInputStream(), PipeNetworkInfo.class, params);
                
                // 转换文本为字典值
                List<PipeNetworkInfo> convertedList = convertTextToDictValues(list);
                
                // 批量保存
                long start = System.currentTimeMillis();
                service.saveBatch(convertedList);
                log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
                return Result.ok("文件导入成功！数据行数：" + convertedList.size());
            } catch (Exception e) {
                String msg = e.getMessage();
                log.error(msg, e);
                if(msg!=null && msg.indexOf("Duplicate entry")>=0){
                    return Result.error("文件导入失败:有重复数据！");
                }else{
                    return Result.error("文件导入失败:" + e.getMessage());
                }
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("文件导入失败！");
    }
    
    /**
     * 将文本转换为字典值
     */
    private List<PipeNetworkInfo> convertTextToDictValues(List<PipeNetworkInfo> list) {
        // 获取资产类型字典（文本->值）
        List<DictModel> assetTypeDict = queryDictItemsByCode("pipe_network_type");
        Map<String, String> assetTypeTextToValueMap = new HashMap<>();
        for (DictModel dict : assetTypeDict) {
            assetTypeTextToValueMap.put(dict.getText(), dict.getValue());
        }
        
        // 创建行政区划反向映射（文本->值）
        Map<String, String> regionTextToValueMap = new HashMap<>();
        for (Map.Entry<String, String> entry : REGION_MAP.entrySet()) {
            regionTextToValueMap.put(entry.getValue(), entry.getKey());
        }
        
        // 转换数据
        List<PipeNetworkInfo> convertedList = new ArrayList<>();
        for (PipeNetworkInfo item : list) {
            // 转换资产类型（文本->值）
            if (oConvertUtils.isNotEmpty(item.getAssetType())) {
                String assetTypeValue = assetTypeTextToValueMap.get(item.getAssetType());
                if (oConvertUtils.isNotEmpty(assetTypeValue)) {
                    item.setAssetType(assetTypeValue);
                }
            }
            
            // 转换行政区划（文本->值）
            if (oConvertUtils.isNotEmpty(item.getRegion())) {
                String regionValue = regionTextToValueMap.get(item.getRegion());
                if (oConvertUtils.isNotEmpty(regionValue)) {
                    item.setRegion(regionValue);
                }
            }
            
            convertedList.add(item);
        }
        return convertedList;
    }
    
    /**
     * 获取导入模板（带下拉框）
     *
     * @param response
     */
    @RequiresPermissions("pipenetwork:pipe_network_info:importExcel")
    @GetMapping(value = "/getImportTemplate")
    public void getImportTemplate(HttpServletResponse response) {
        OutputStream out = null;
        Workbook workbook = null;
        try {
            // 创建工作簿
            workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("管网资产导入模板");
            
            // 创建标题行
            Row titleRow = sheet.createRow(0);
            String[] headers = {"资产类型", "行政区划", "GIS编码", "分类码", "所在道路", "地面高程(m)", 
                                "管材", "口径(mm)", "高程(m)", "埋深(m)", "经度", "纬度"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = titleRow.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }
            
            // 获取资产类型字典数据
            List<String> assetTypeOptions = new ArrayList<>();
            try {
                List<DictModel> assetTypeDict = queryDictItemsByCode("pipe_network_type");
                if (assetTypeDict != null && !assetTypeDict.isEmpty()) {
                    for (DictModel dict : assetTypeDict) {
                        if (dict.getText() != null) {
                            assetTypeOptions.add(dict.getText());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("获取资产类型字典失败", e);
            }
            
            // 获取行政区划选项
            List<String> regionOptions = new ArrayList<>(REGION_MAP.values());
            
            // 创建数据验证（下拉框）
            DataValidationHelper validationHelper = sheet.getDataValidationHelper();
            
            // 资产类型下拉框（第1列，从第2行开始）
            if (!assetTypeOptions.isEmpty()) {
                try {
                    DataValidationConstraint assetTypeConstraint = validationHelper.createExplicitListConstraint(
                        assetTypeOptions.toArray(new String[0])
                    );
                    CellRangeAddressList assetTypeRange = new CellRangeAddressList(1, 10000, 0, 0);
                    DataValidation assetTypeValidation = validationHelper.createValidation(assetTypeConstraint, assetTypeRange);
                    assetTypeValidation.setSuppressDropDownArrow(true);
                    assetTypeValidation.setShowErrorBox(true);
                    assetTypeValidation.setErrorStyle(DataValidation.ErrorStyle.STOP);
                    assetTypeValidation.createErrorBox("错误", "请从下拉列表中选择资产类型");
                    sheet.addValidationData(assetTypeValidation);
                } catch (Exception e) {
                    log.error("创建资产类型下拉框失败", e);
                }
            }
            
            // 行政区划下拉框（第2列，从第2行开始）
            if (!regionOptions.isEmpty()) {
                try {
                    DataValidationConstraint regionConstraint = validationHelper.createExplicitListConstraint(
                        regionOptions.toArray(new String[0])
                    );
                    CellRangeAddressList regionRange = new CellRangeAddressList(1, 10000, 1, 1);
                    DataValidation regionValidation = validationHelper.createValidation(regionConstraint, regionRange);
                    regionValidation.setSuppressDropDownArrow(true);
                    regionValidation.setShowErrorBox(true);
                    regionValidation.setErrorStyle(DataValidation.ErrorStyle.STOP);
                    regionValidation.createErrorBox("错误", "请从下拉列表中选择行政区划");
                    sheet.addValidationData(regionValidation);
                } catch (Exception e) {
                    log.error("创建行政区划下拉框失败", e);
                }
            }
            
            // 设置列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.setColumnWidth(i, 4000);
            }
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + 
                URLEncoder.encode("管网资产导入模板.xlsx", "UTF-8"));
            
            // 输出文件
            out = response.getOutputStream();
            workbook.write(out);
            out.flush();
        } catch (Exception e) {
            log.error("生成导入模板失败", e);
            try {
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write("生成模板失败：" + e.getMessage());
            } catch (Exception ex) {
                log.error("写入错误信息失败", ex);
            }
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (workbook != null) {
                    workbook.close();
                }
            } catch (Exception e) {
                log.error("关闭资源失败", e);
            }
        }
    }

}
