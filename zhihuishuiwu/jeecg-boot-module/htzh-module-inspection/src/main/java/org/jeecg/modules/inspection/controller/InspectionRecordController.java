package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.poi.ss.formula.functions.T;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionRecord;
import org.jeecg.modules.inspection.entity.InspectionTrajectory;
import org.jeecg.modules.inspection.service.IInspectionRecordService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.inspection.service.IInspectionTrajectoryService;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.service.ITFilesService;
import org.jeecg.modules.workflow.flow.entity.StartProcessReturnDTO;
import org.jeecg.modules.workflow.flow.entity.bo.CompleteTaskBo;
import org.jeecg.modules.workflow.flow.entity.bo.StartProcessBo;
import org.jeecg.modules.workflow.flow.service.IFlwTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 巡检记录
 * @Author: jeecg-boot
 * @Date:   2025-07-15
 * @Version: V1.0
 */
@Tag(name="巡检记录")
@RestController
@RequestMapping("/inspection/inspectionRecord")
@Slf4j
public class InspectionRecordController extends JeecgController<InspectionRecord, IInspectionRecordService> {
	@Autowired
	private IInspectionRecordService inspectionRecordService;

	@Autowired
	 private IFlwTaskService flwTaskService ;

	 @Autowired
	 private ITFilesService tFilesService;

	 @Autowired
	 private IInspectionTrajectoryService trajectoryService;

	 @Operation(summary="巡检记录-分页列表查询")
	 @GetMapping(value = "/list")
	 public Result<IPage<InspectionRecord>> queryPageList(InspectionRecord inspectionRecord,
														  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
														  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
														  HttpServletRequest req) {
		 QueryWrapper<InspectionRecord> queryWrapper = QueryGenerator.initQueryWrapper(inspectionRecord, req.getParameterMap());

		 // 直接覆盖排序条件
		 queryWrapper.last("ORDER BY task_status ASC");

		 Page<InspectionRecord> page = new Page<InspectionRecord>(pageNo, pageSize);
		 final IPage<InspectionRecord> recordPage = inspectionRecordService.page(page, queryWrapper);

		 if (recordPage.getRecords().size()>0) {
			 for (int i = 0; i < recordPage.getRecords().size(); i++ ){
				 TFiles tFiles = new TFiles();
				 tFiles.setPid(recordPage.getRecords().get(i).getId());
				 final List<TFiles> files = tFilesService.getList(tFiles);
				 recordPage.getRecords().get(i).setTFilesList(files);
			 }
		 }

		 IPage<InspectionRecord> pageList = recordPage;
		 return Result.OK(pageList);
	 }
	
	/**
	 *   添加
	 *
	 * @param inspectionRecord
	 * @return
	 */
	@AutoLog(value = "巡检记录-添加")
	@Operation(summary="巡检记录-添加")
	@RequiresPermissions("inspection:inspection_record:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody InspectionRecord inspectionRecord) {
		inspectionRecordService.save(inspectionRecord);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param inspectionRecord
	 * @return
	 */
	@AutoLog(value = "巡检记录-编辑")
	@Operation(summary="巡检记录-编辑")
	@RequiresPermissions("inspection:inspection_record:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody InspectionRecord inspectionRecord) {
		inspectionRecordService.updateById(inspectionRecord);
		return Result.OK("编辑成功!");
	}

	 /**
	  *  开始巡检
	  *
	  * @param inspectionRecord
	  * @return
	  */
	 @AutoLog(value = "巡检记录-开始巡检")
	 @Operation(summary="巡检记录-开始巡检")
	 @RequiresPermissions("inspection:inspection_record:startInspection")
	 @RequestMapping(value = "/startInspection", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> startInspection(@RequestBody InspectionRecord inspectionRecord) {
		 inspectionRecordService.startInspection(inspectionRecord);
		 return Result.OK("开始巡检成功!");
	 }

	 /**
	  *  结束巡检
	  *
	  * @param inspectionRecord
	  * @return
	  */
	 @AutoLog(value = "巡检记录-结束巡检")
	 @Operation(summary="巡检记录-结束巡检")
	 @RequiresPermissions("inspection:inspection_record:endInspection")
	 @RequestMapping(value = "/endInspection", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> endInspection(@RequestBody InspectionRecord inspectionRecord) {
		 inspectionRecordService.endInspection(inspectionRecord);
		 return Result.OK("结束巡检成功!");
	 }

	 /**
	  *  巡检内容填写
	  *
	  * @param inspectionRecord
	  * @return
	  */
	 @AutoLog(value = "巡检记录-巡检内容填写")
	 @Operation(summary="巡检记录-巡检内容填写")
//	 @RequiresPermissions("inspection:inspection_record:contentFilling")
	 @RequestMapping(value = "/contentFilling", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> contentFilling(@RequestBody InspectionRecord inspectionRecord) {
		 inspectionRecord.setTaskStatus("2");
		 inspectionRecord.setActualEndTime(new Date());
		 inspectionRecordService.updateById(inspectionRecord);
		 //新增附件
		 if(inspectionRecord.getTFilesList() != null && !inspectionRecord.getTFilesList().isEmpty()) {
			 QueryWrapper<TFiles> deleteFrontQuery = new QueryWrapper<>();
			 deleteFrontQuery.eq("pid", inspectionRecord.getId()).eq("type", "xjtj");
			 tFilesService.remove(deleteFrontQuery);
			 for(TFiles tFiles : inspectionRecord.getTFilesList()){
				 TFiles newFile = new TFiles();
				 newFile.setType("xjtj");
				 newFile.setPid(inspectionRecord.getId());
				 newFile.setFileName(tFiles.getFileName());
				 newFile.setFileUrl(tFiles.getFileUrl());
				 newFile.setFileExtension(tFiles.getFileExtension());
				 newFile.setFileType("0");
				 newFile.setOriginFileFame(tFiles.getOriginFileFame());
				 tFilesService.save(newFile);
			 }
		 }
		 //新增流程
		 StartProcessBo bo =new StartProcessBo();
		 bo.setBusinessId(inspectionRecord.getId());
		 bo.setFlowCode("leave8");
		 final StartProcessReturnDTO returnDTO = flwTaskService.startWorkFlow(bo);
		 Long taskId = returnDTO.getTaskId();
		 CompleteTaskBo completeTaskBo = new CompleteTaskBo();
		 completeTaskBo.setTaskId(taskId);
		 flwTaskService.completeTask(completeTaskBo);
		 return Result.OK("巡检内容填写成功!");
	 }

	 /**
	  *  转维修工单
	  *
	  * @param inspectionRecord
	  * @return
	  */
	 @AutoLog(value = "巡检记录-转维修工单")
	 @Operation(summary="巡检记录-转维修工单")
	 @RequiresPermissions("inspection:inspection_record:transferRepair")
	 @RequestMapping(value = "/transferRepair", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> transferRepair(@RequestBody InspectionRecord inspectionRecord) {
		 inspectionRecordService.transferRepair(inspectionRecord);
		 return Result.OK("转维修工单成功!");
	 }

	 //运营驾驶舱---巡检完成率
	 @GetMapping("/getInspectionStats")
	 @Operation(summary="巡检记录-获取巡检统计信息")
	 public Result<InspectionRecord> getInspectionStats() {
		 InspectionRecord stats = inspectionRecordService.getInspectionStats();
		 return Result.OK(stats);
	 }
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "巡检记录-通过id删除")
	@Operation(summary="巡检记录-通过id删除")
	@RequiresPermissions("inspection:inspection_record:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		inspectionRecordService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "巡检记录-批量删除")
	@Operation(summary="巡检记录-批量删除")
	@RequiresPermissions("inspection:inspection_record:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.inspectionRecordService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "巡检记录-通过id查询")
	@Operation(summary="巡检记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionRecord> queryById(@RequestParam(name="id",required=true) String id) {
		try {
			InspectionRecord inspectionRecord = inspectionRecordService.getById(id);

			if(inspectionRecord == null) {
				return Result.error("未找到对应数据");
			}

			// 修复后的正确写法
			LambdaQueryWrapper<InspectionTrajectory> queryWrapper = new LambdaQueryWrapper<>();
			queryWrapper.eq(InspectionTrajectory::getTaskId, id);

			List<InspectionTrajectory> trajectoryList = trajectoryService.list(queryWrapper);
			inspectionRecord.setTrajectoryList(trajectoryList);

			TFiles tFiles = new TFiles();
			tFiles.setPid(inspectionRecord.getId());
			tFiles.setType("xjtj");
			inspectionRecord.setTFilesList(tFilesService.getList(tFiles));

			return Result.OK(inspectionRecord);
		} catch (Exception e) {
			log.error("查询巡检记录失败，ID: {}", id, e);
			return Result.error("查询失败: " + e.getMessage());
		}
	}
    /**
    * 导出excel
    *
    * @param request
    * @param inspectionRecord
    */
    @RequiresPermissions("inspection:inspection_record:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, InspectionRecord inspectionRecord) {
        return super.exportXls(request, inspectionRecord, InspectionRecord.class, "巡检记录");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inspection:inspection_record:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, InspectionRecord.class);
    }

}
