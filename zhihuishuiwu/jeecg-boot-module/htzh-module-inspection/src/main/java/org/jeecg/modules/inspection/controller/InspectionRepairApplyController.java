package org.jeecg.modules.inspection.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.inspection.entity.InspectionRepairApply;
import org.jeecg.modules.inspection.service.IInspectionRepairApplyService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.managesystem.entity.TFiles;
import org.jeecg.modules.managesystem.service.ITFilesService;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.service.ISysDepartService;
import org.jeecg.modules.workflow.flow.entity.StartProcessReturnDTO;
import org.jeecg.modules.workflow.flow.entity.bo.CompleteTaskBo;
import org.jeecg.modules.workflow.flow.entity.bo.StartProcessBo;
import org.jeecg.modules.workflow.flow.service.IFlwTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

/**
 * @Description: 维修申请
 * @Author: jeecg-boot
 * @Date:   2025-07-21
 * @Version: V1.0
 */
@Tag(name="维修申请")
@RestController
@RequestMapping("/inspection/inspectionRepairApply")
@Slf4j
public class InspectionRepairApplyController extends JeecgController<InspectionRepairApply, IInspectionRepairApplyService> {
	@Autowired
	private IInspectionRepairApplyService inspectionRepairApplyService;

	@Autowired
	private ISysDepartService sysDepartService;

	@Autowired
	private IFlwTaskService flwTaskService ;

	@Autowired
	private ITFilesService tFilesService;

	/**
	 * 分页列表查询（带序号）
	 *
	 * @param inspectionRepairApply
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@Operation(summary="维修申请-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<InspectionRepairApply>> queryPageList(InspectionRepairApply inspectionRepairApply,
															  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															  HttpServletRequest req) {
		QueryWrapper<InspectionRepairApply> queryWrapper = QueryGenerator.initQueryWrapper(inspectionRepairApply, req.getParameterMap());
		Page<InspectionRepairApply> page = new Page<InspectionRepairApply>(pageNo, pageSize);

		// 查询分页数据
		IPage<InspectionRepairApply> pageList = inspectionRepairApplyService.page(page, queryWrapper);

		// 为每条记录添加序号和附件
		if (pageList.getRecords() != null && !pageList.getRecords().isEmpty()) {
			// 计算序号：序号 = (当前页码 - 1) * 每页大小 + 当前行索引 + 1
			int startNumber = (pageNo - 1) * pageSize + 1;

			for (int i = 0; i < pageList.getRecords().size(); i++) {
				InspectionRepairApply apply = pageList.getRecords().get(i);
				// 查询附件
				QueryWrapper<TFiles> fileQuery = new QueryWrapper<>();
				fileQuery.eq("pid", apply.getId());
				fileQuery.eq("type", "wxsq");
				List<TFiles> files = tFilesService.list(fileQuery);
				apply.setTFilesList(files);
			}
		}
		return Result.OK(pageList);
	}

	/**
	 * 添加（使用事务确保数据一致性）
	 *
	 * @param inspectionRepairApply
	 * @return
	 */
	@AutoLog(value = "维修申请-添加")
	@Operation(summary="维修申请-添加")
	@RequiresPermissions("inspection:inspection_repair_apply:add")
	@PostMapping(value = "/add")
	@Transactional(rollbackFor = Exception.class)
	public Result<String> add(@RequestBody InspectionRepairApply inspectionRepairApply) {
		try {
			log.info("接收到维修申请数据: {}", inspectionRepairApply);

			if (inspectionRepairApply.getTFilesList() != null) {
				log.info("附件列表大小: {}", inspectionRepairApply.getTFilesList().size());
				for (TFiles file : inspectionRepairApply.getTFilesList()) {
					log.info("附件: fileName={}, fileUrl={}, originFileFame={}",
							file.getFileName(), file.getFileUrl(), file.getOriginFileFame());
				}
			} else {
				log.info("附件列表为空");
			}

			// 1. 获取部门信息
			SysDepart depart = sysDepartService.getById(inspectionRepairApply.getApplyDeptId());
			if (depart != null) {
				inspectionRepairApply.setApplyDeptName(depart.getDepartName());
			}

			// 2. 保存维修申请
			boolean saveResult = inspectionRepairApplyService.save(inspectionRepairApply);
			if (!saveResult) {
				return Result.error("保存维修申请失败");
			}

			// 3. 保存附件（如果有）
			saveAttachmentFiles(inspectionRepairApply);

			// 4. 启动流程
			startWorkflow(inspectionRepairApply);

			return Result.OK("添加成功！");
		} catch (Exception e) {
			log.error("添加维修申请失败", e);
			return Result.error("添加失败：" + e.getMessage());
		}
	}

	/**
	 * 保存附件文件
	 */
	private void saveAttachmentFiles(InspectionRepairApply inspectionRepairApply) {
		if (inspectionRepairApply.getTFilesList() != null && !inspectionRepairApply.getTFilesList().isEmpty()) {
			for (TFiles tFiles : inspectionRepairApply.getTFilesList()) {
				// 创建新的文件记录
				TFiles newFile = new TFiles();
				newFile.setType("wxsq");
				newFile.setPid(inspectionRepairApply.getId());
				newFile.setFileName(tFiles.getFileName());
				newFile.setFileUrl(tFiles.getFileUrl());
				newFile.setFileExtension(tFiles.getFileExtension());
				newFile.setFileType("0");

				// 注意：这里根据实际情况设置文件名
				// 如果前端传了 originFileFame，使用它；否则使用 fileName
				if (tFiles.getOriginFileFame() != null && !tFiles.getOriginFileFame().isEmpty()) {
					newFile.setOriginFileFame(tFiles.getOriginFileFame());
				} else {
					newFile.setOriginFileFame(tFiles.getFileName());
				}

				// 保存文件记录
				tFilesService.save(newFile);
			}
			log.info("成功保存 {} 个附件到维修申请ID: {}",
					inspectionRepairApply.getTFilesList().size(),
					inspectionRepairApply.getId());
		}
	}

	/**
	 * 启动工作流
	 */
	private void startWorkflow(InspectionRepairApply inspectionRepairApply) {
		try {
			StartProcessBo bo = new StartProcessBo();
			bo.setBusinessId(inspectionRepairApply.getId());
			bo.setFlowCode("leave4");
			StartProcessReturnDTO returnDTO = flwTaskService.startWorkFlow(bo);
			Long taskId = returnDTO.getTaskId();

			CompleteTaskBo completeTaskBo = new CompleteTaskBo();
			completeTaskBo.setTaskId(taskId);
			flwTaskService.completeTask(completeTaskBo);

			log.info("成功启动流程，业务ID: {}", inspectionRepairApply.getId());
		} catch (Exception e) {
			log.error("启动流程失败，业务ID: {}", inspectionRepairApply.getId(), e);
			// 注意：这里根据业务需求决定是否抛出异常
			// 如果流程启动失败，可能不需要回滚主业务数据
		}
	}

	/**
	 * 编辑（使用事务确保数据一致性）
	 *
	 * @param inspectionRepairApply
	 * @return
	 */
	@AutoLog(value = "维修申请-编辑")
	@Operation(summary="维修申请-编辑")
	@RequiresPermissions("inspection:inspection_repair_apply:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	@Transactional(rollbackFor = Exception.class)
	public Result<String> edit(@RequestBody InspectionRepairApply inspectionRepairApply) {
		try {
			// 1. 获取部门信息
			SysDepart depart = sysDepartService.getById(inspectionRepairApply.getApplyDeptId());
			if (depart != null) {
				inspectionRepairApply.setApplyDeptName(depart.getDepartName());
			}

			// 2. 更新维修申请
			boolean updateResult = inspectionRepairApplyService.updateById(inspectionRepairApply);
			if (!updateResult) {
				return Result.error("更新维修申请失败");
			}

			// 3. 删除旧附件（如果前端传了新附件列表）
			if (inspectionRepairApply.getTFilesList() != null) {
				QueryWrapper<TFiles> deleteQuery = new QueryWrapper<>();
				deleteQuery.eq("pid", inspectionRepairApply.getId())
						.eq("type", "wxsq");
				tFilesService.remove(deleteQuery);
			}

			// 4. 保存新附件（如果有）
			saveAttachmentFiles(inspectionRepairApply);

			// 5. 重新启动流程（根据业务需求，可能需要注释掉）
			// startWorkflow(inspectionRepairApply);

			return Result.OK("编辑成功!");
		} catch (Exception e) {
			log.error("编辑维修申请失败", e);
			return Result.error("编辑失败：" + e.getMessage());
		}
	}

	/**
	 * 转维修工单
	 *
	 * @param inspectionRepairApply
	 * @return
	 */
	@AutoLog(value = "维修申请-转维修工单")
	@Operation(summary="维修申请-转维修工单")
	@RequiresPermissions("inspection:inspection_repair_apply:transferRepair")
	@RequestMapping(value = "/transferRepair", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> transferRepair(@RequestBody InspectionRepairApply inspectionRepairApply) {
		inspectionRepairApplyService.transferRepair(inspectionRepairApply);
		return Result.OK("转维修工单成功!");
	}

	/**
	 * 通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "维修申请-通过id删除")
	@Operation(summary="维修申请-通过id删除")
	@RequiresPermissions("inspection:inspection_repair_apply:delete")
	@DeleteMapping(value = "/delete")
	@Transactional(rollbackFor = Exception.class)
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		try {
			// 1. 删除附件
			QueryWrapper<TFiles> deleteQuery = new QueryWrapper<>();
			deleteQuery.eq("pid", id).eq("type", "wxsq");
			tFilesService.remove(deleteQuery);

			// 2. 删除主表记录
			inspectionRepairApplyService.removeById(id);

			return Result.OK("删除成功!");
		} catch (Exception e) {
			log.error("删除维修申请失败，ID: {}", id, e);
			return Result.error("删除失败：" + e.getMessage());
		}
	}

	/**
	 * 批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "维修申请-批量删除")
	@Operation(summary="维修申请-批量删除")
	@RequiresPermissions("inspection:inspection_repair_apply:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	@Transactional(rollbackFor = Exception.class)
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		try {
			List<String> idList = Arrays.asList(ids.split(","));

			// 1. 批量删除附件
			QueryWrapper<TFiles> deleteQuery = new QueryWrapper<>();
			deleteQuery.in("pid", idList).eq("type", "wxsq");
			tFilesService.remove(deleteQuery);

			// 2. 批量删除主表记录
			this.inspectionRepairApplyService.removeByIds(idList);

			return Result.OK("批量删除成功!");
		} catch (Exception e) {
			log.error("批量删除维修申请失败，IDs: {}", ids, e);
			return Result.error("批量删除失败：" + e.getMessage());
		}
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@Operation(summary="维修申请-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<InspectionRepairApply> queryById(@RequestParam(name="id",required=true) String id) {
		InspectionRepairApply inspectionRepairApply = inspectionRepairApplyService.getById(id);
		if(inspectionRepairApply == null) {
			return Result.error("未找到对应数据");
		}

		// 查询附件
		QueryWrapper<TFiles> fileQuery = new QueryWrapper<>();
		fileQuery.eq("pid", id).eq("type", "wxsq");
		List<TFiles> files = tFilesService.list(fileQuery);
		inspectionRepairApply.setTFilesList(files);

		return Result.OK(inspectionRepairApply);
	}

	/**
	 * 导出excel
	 *
	 * @param request
	 * @param inspectionRepairApply
	 */
	@RequiresPermissions("inspection:inspection_repair_apply:exportXls")
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(HttpServletRequest request, InspectionRepairApply inspectionRepairApply) {
		return super.exportXls(request, inspectionRepairApply, InspectionRepairApply.class, "维修申请");
	}

	/**
	 * 通过excel导入数据
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequiresPermissions("inspection:inspection_repair_apply:importExcel")
	@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		return super.importExcel(request, response, InspectionRepairApply.class);
	}
}